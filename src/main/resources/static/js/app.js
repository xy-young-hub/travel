/* 旅行社区 · AI 行程规划 前端逻辑（原生 JS，无需构建） */
(function () {
    'use strict';

    // ==================== 工具 ====================
    const $ = (sel, root = document) => root.querySelector(sel);
    const $$ = (sel, root = document) => Array.from(root.querySelectorAll(sel));

    const esc = (v) => String(v == null ? '' : v).replace(/[&<>"']/g, (c) => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }[c]));

    let toastTimer = null;
    function toast(msg) {
        const el = $('#toast');
        el.textContent = msg;
        el.classList.add('show');
        clearTimeout(toastTimer);
        toastTimer = setTimeout(() => el.classList.remove('show'), 2200);
    }

    function fmtTime(str) {
        if (!str) return '';
        const d = new Date(String(str).replace(' ', 'T'));
        if (isNaN(d.getTime())) return String(str);
        const p = (n) => String(n).padStart(2, '0');
        return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}`;
    }

    function initial(name) {
        const s = String(name || '游').trim();
        return s ? s.slice(0, 1).toUpperCase() : '游';
    }

    // ==================== 状态 ====================
    const store = {
        token: localStorage.getItem('travel_token') || '',
        user: JSON.parse(localStorage.getItem('travel_user') || 'null'),
        authMode: 'login',
        feed: { page: 1, size: 10, sort: 'latest', keyword: '', total: 0, hasMore: false, items: [] },
        chat: { threadId: null, busy: false, lastPlan: '' },
        myPosts: []
    };

    // ==================== 请求封装 ====================
    async function api(path, options = {}) {
        const { method = 'GET', body } = options;
        const headers = {};
        if (body !== undefined) headers['Content-Type'] = 'application/json';
        if (store.token) headers['Authorization'] = store.token;

        const res = await fetch(path, {
            method,
            headers,
            body: body === undefined ? undefined : JSON.stringify(body)
        });

        if (res.status === 401) {
            onUnauthorized();
            throw new Error('登录已过期，请重新登录');
        }

        const json = await res.json().catch(() => null);
        if (!json) throw new Error('服务端返回异常（HTTP ' + res.status + '）');
        if (json.code !== 200) throw new Error(json.message || '请求失败');
        return json.data;
    }

    function onUnauthorized() {
        store.token = '';
        store.user = null;
        localStorage.removeItem('travel_token');
        localStorage.removeItem('travel_user');
        showAuth();
    }

    // ==================== 登录 / 注册 ====================
    function setAuthMode(mode) {
        store.authMode = mode;
        $('#tab-login').classList.toggle('active', mode === 'login');
        $('#tab-register').classList.toggle('active', mode === 'register');
        $('#wrap-confirm').classList.toggle('hidden', mode === 'login');
        $('#btn-submit').textContent = mode === 'login' ? '登录' : '注册并登录';
    }

    async function submitAuth() {
        const username = $('#in-user').value.trim();
        const password = $('#in-pass').value;

        if (!username) return toast('请输入用户名');
        if (!password) return toast('请输入密码');

        const btn = $('#btn-submit');
        btn.disabled = true;

        try {
            if (store.authMode === 'register') {
                const confirmPassword = $('#in-confirm').value;
                if (password.length < 6) throw new Error('密码长度不能少于 6 位');
                if (password !== confirmPassword) throw new Error('两次输入的密码不一致');

                await api('/user/register', {
                    method: 'POST',
                    body: { username, password, confirmPassword }
                });
                toast('注册成功，正在登录…');
            }

            const data = await api('/login', { method: 'POST', body: { username, password } });
            if (!data || !data.token) throw new Error('登录失败');

            store.token = data.token;
            store.user = { userId: data.userId, userName: data.userName || username };
            localStorage.setItem('travel_token', data.token);
            localStorage.setItem('travel_user', JSON.stringify(store.user));

            $('#in-pass').value = '';
            $('#in-confirm').value = '';
            showApp();
            toast('欢迎回来，' + store.user.userName);
        } catch (e) {
            toast(e.message || '操作失败');
        } finally {
            btn.disabled = false;
        }
    }

    function showAuth() {
        $('#app').classList.add('hidden');
        $('#auth').classList.remove('hidden');
    }

    function showApp() {
        $('#auth').classList.add('hidden');
        $('#app').classList.remove('hidden');

        const name = store.user ? store.user.userName : '—';
        $('#me-name').textContent = name;
        $('#me-name2').textContent = name;
        $('#me-avatar').textContent = initial(name);
        $('#me-avatar2').textContent = initial(name);

        switchView('feed');
        loadFeed(true);
        refreshBadge();
    }

    function logout() {
        store.token = '';
        store.user = null;
        store.feed.items = [];
        store.chat.threadId = null;
        localStorage.removeItem('travel_token');
        localStorage.removeItem('travel_user');
        $('#feed-list').innerHTML = '';
        $('#chat-list').innerHTML = '';
        showAuth();
    }

    // ==================== 视图切换 ====================
    const VIEW_TITLE = { feed: '社区', ai: 'AI 规划', msg: '消息', me: '我的' };

    function switchView(view) {
        ['feed', 'ai', 'msg', 'me'].forEach((v) => {
            $('#view-' + v).classList.toggle('hidden', v !== view);
        });
        $$('.tabbar button').forEach((b) => b.classList.toggle('active', b.dataset.view === view));
        $('#page-title').textContent = VIEW_TITLE[view] || '社区';

        if (view === 'msg') loadNotifications();
        if (view === 'me') loadMyPosts();
    }

    // ==================== 社区信息流 ====================
    async function loadFeed(reset) {
        if (reset) {
            store.feed.page = 1;
            store.feed.items = [];
            $('#feed-list').innerHTML = '';
        }

        const btnMore = $('#btn-more');
        btnMore.disabled = true;

        try {
            const q = new URLSearchParams({
                page: String(store.feed.page),
                size: String(store.feed.size),
                sort: store.feed.sort
            });
            if (store.feed.keyword) q.set('address', store.feed.keyword);

            const data = await api('/post/list?' + q.toString());
            const list = (data && data.list) || [];

            store.feed.items = store.feed.items.concat(list);
            store.feed.hasMore = !!(data && data.hasMore);
            store.feed.total = (data && data.total) || 0;

            list.forEach((post) => $('#feed-list').insertAdjacentHTML('beforeend', cardHtml(post)));

            $('#feed-empty').classList.toggle('hidden', store.feed.items.length > 0);
            btnMore.classList.toggle('hidden', !store.feed.hasMore);
        } catch (e) {
            if (store.token) toast(e.message);
            $('#feed-empty').classList.remove('hidden');
        } finally {
            btnMore.disabled = false;
        }
    }

    function cardHtml(post) {
        const liked = !!post.liked;
        const tags = [];
        if (post.travelDestination) tags.push(`<span class="tag">📍 ${esc(post.travelDestination)}</span>`);
        if (post.peopleMoney != null && post.peopleMoney !== '') tags.push(`<span class="tag money">💰 ${esc(post.peopleMoney)}</span>`);

        const hasAi = post.aiContent && String(post.aiContent).trim();
        return `
        <article class="post-card" data-id="${post.id}">
            <div class="post-head">
                <span class="avatar">${esc(initial(post.userName))}</span>
                <div class="post-who">
                    <b>${esc(post.userName || '匿名旅行者')}</b>
                    <span>${esc(fmtTime(post.createdAt))}</span>
                </div>
            </div>
            ${tags.length ? `<div class="post-tags">${tags.join('')}</div>` : ''}
            <h3 class="post-title">${esc(post.postContent || '（无标题）')}</h3>
            ${hasAi ? `<p class="post-ai">${esc(post.aiContent)}</p>` : ''}
            <div class="post-foot">
                <button class="act ${liked ? 'liked' : ''}" data-action="like" data-id="${post.id}">
                    <i>${liked ? '❤️' : '🤍'}</i><span>${post.likeCount || 0}</span>
                </button>
                <button class="act" data-action="comment" data-id="${post.id}">
                    <i>💬</i><span>${post.commentCount || 0}</span>
                </button>
            </div>
        </article>`;
    }

    function findPost(id) {
        return store.feed.items.concat(store.myPosts).find((p) => String(p.id) === String(id));
    }

    async function toggleLike(id, btn) {
        const post = findPost(id);
        if (!post) return;
        const liked = !!post.liked;

        btn.disabled = true;
        try {
            await api('/like/post/' + id, { method: liked ? 'DELETE' : 'POST' });
            post.liked = !liked;
            post.likeCount = Math.max(0, (post.likeCount || 0) + (liked ? -1 : 1));

            btn.classList.toggle('liked', post.liked);
            btn.querySelector('i').textContent = post.liked ? '❤️' : '🤍';
            btn.querySelector('span').textContent = post.likeCount;

            if (!liked) toast('已点赞');
        } catch (e) {
            toast(e.message);
        } finally {
            btn.disabled = false;
        }
    }

    // ==================== 帖子详情 / 评论 ====================
    async function openDetail(id) {
        const sheet = $('#detail');
        sheet.classList.remove('hidden');
        const box = $('#detail-content');
        box.innerHTML = '<div class="empty">加载中…</div>';

        try {
            const [post, comments] = await Promise.all([
                api('/post/get?id=' + id),
                api('/comment/post/' + id)
            ]);
            if (!post) {
                box.innerHTML = '<div class="empty">帖子不存在或已删除</div>';
                return;
            }
            box.innerHTML = detailHtml(post, comments || []);
        } catch (e) {
            box.innerHTML = `<div class="empty">${esc(e.message)}</div>`;
        }
    }

    function detailHtml(post, comments) {
        const commentList = comments.length
            ? comments.map((c) => `
                <div class="comment">
                    <span class="avatar">${esc(initial(c.userName))}</span>
                    <div class="comment-body">
                        <b>${esc(c.userName || '匿名')}</b>
                        <p>${esc(c.content)}</p>
                    </div>
                </div>`).join('')
            : '<div class="hint">还没有评论，来说两句吧</div>';

        return `
            <div class="post-head">
                <span class="avatar">${esc(initial(post.userName))}</span>
                <div class="post-who">
                    <b>${esc(post.userName || '匿名旅行者')}</b>
                    <span>${esc(fmtTime(post.createdAt))}</span>
                </div>
            </div>
            <h2 class="post-title">${esc(post.postContent || '（无标题）')}</h2>
            <div class="post-tags">
                ${post.travelDestination ? `<span class="tag">📍 ${esc(post.travelDestination)}</span>` : ''}
                ${post.peopleMoney != null ? `<span class="tag money">💰 ${esc(post.peopleMoney)}</span>` : ''}
                <span class="tag">❤️ ${post.likeCount || 0}</span>
            </div>
            ${post.aiContent ? `<div class="detail-ai">${esc(post.aiContent)}</div>` : ''}
            <div class="comments">
                <h4>评论 ${comments.length}</h4>
                ${commentList}
                <div class="comment-input">
                    <input id="in-comment" type="text" placeholder="写评论…" maxlength="300">
                    <button type="button" data-action="send-comment" data-id="${post.id}">发送</button>
                </div>
            </div>`;
    }

    async function sendComment(postId) {
        const input = $('#in-comment');
        const content = input ? input.value.trim() : '';
        if (!content) return toast('评论内容不能为空');

        try {
            await api('/comment/add', { method: 'POST', body: { postId: Number(postId), content } });
            input.value = '';
            toast('评论成功');
            await openDetail(postId);

            // 同步卡片上的评论数
            const post = findPost(postId);
            if (post) {
                post.commentCount = (post.commentCount || 0) + 1;
                const card = $(`.post-card[data-id="${postId}"] .act[data-action="comment"] span`);
                if (card) card.textContent = post.commentCount;
            }
        } catch (e) {
            toast(e.message);
        }
    }

    // ==================== AI 对话（SSE 流式） ====================
    function chatScrollToEnd() {
        const list = $('#chat-list');
        list.scrollTop = list.scrollHeight;
    }

    function appendBubble(role, text) {
        const row = document.createElement('div');
        row.className = 'bubble-row ' + role;
        row.innerHTML = `<div class="bubble">${esc(text)}</div>`;
        $('#chat-list').appendChild(row);
        chatScrollToEnd();
        return row;
    }

    // ---- 打字机：后端一次性推来的整段文字，在这里排队、按小段慢慢吐 ----
    const activeTypers = new Set();

    function createTyper(bubble) {
        return {
            queue: '',
            timer: null,
            done: false,
            stopped: false,
            onDone: null,
            bubble,
            written: 0,
            targetSeconds: 18,

            push(text) {
                if (this.stopped || !text) return;
                this.queue += text;
                if (!this.timer) this.start();
            },

            start() {
                activeTypers.add(this);
                this.timer = setInterval(() => this.tick(), 45);
            },

            tick() {
                if (this.stopped) return;
                if (!this.queue.length) {
                    if (this.done) this.stop();
                    return;
                }
                // 每 tick 45ms → 每秒约 22 个 tick
                // 目标时长按总字数自适应（约 28 字/秒，10~35 秒），
                // 这样短答案不会一闪而过，长答案也不会「哗」一下全出来。
                const ticksLeft = Math.max(1, Math.round(this.targetSeconds * (1000 / 45)));
                const take = Math.max(1, Math.min(this.queue.length, Math.ceil(this.queue.length / ticksLeft)));
                this.bubble.textContent += this.queue.slice(0, take);
                this.queue = this.queue.slice(take);
                this.written += take;
                chatScrollToEnd();
            },

            finish(cb) {
                this.done = true;
                this.onDone = cb || null;
                const total = this.written + this.queue.length;
                this.targetSeconds = Math.min(35, Math.max(10, Math.ceil(total / 28)));
                if (!this.timer) this.stop();
            },

            stop() {
                if (this.stopped) return;
                this.stopped = true;
                if (this.timer) clearInterval(this.timer);
                this.timer = null;
                activeTypers.delete(this);
                const cb = this.onDone;
                this.onDone = null;
                if (cb) cb();
            }
        };
    }

    function stopAllTypers() {
        Array.from(activeTypers).forEach((t) => { t.onDone = null; t.stop(); });
    }

    function parseSseBlock(block) {
        const lines = block.split('\n');
        let event = 'message';
        const dataLines = [];
        lines.forEach((line) => {
            if (line.startsWith('event:')) event = line.slice(6).trim();
            else if (line.startsWith('data:')) dataLines.push(line.slice(5).trim());
        });
        if (!dataLines.length) return null;
        const raw = dataLines.join('\n');
        let data = raw;
        try { data = JSON.parse(raw); } catch (e) { /* 非 JSON 原样返回 */ }
        return { event, data };
    }

    function toggleSend(enabled) {
        $('#btn-send').disabled = !enabled;
        $('#btn-send').textContent = enabled ? '发送' : '思考中…';
    }

    async function sendPlan() {
        if (store.chat.busy) return;
        const input = $('#in-chat');
        const plan = input.value.trim();
        if (!plan) return toast('先说说你想去哪儿');

        input.value = '';
        store.chat.lastPlan = plan;
        appendBubble('me', plan);

        const row = appendBubble('ai', '');
        const bubble = row.querySelector('.bubble');
        bubble.textContent = 'AI 正在读你的需求…';
        bubble.classList.add('typing');

        const typer = createTyper(bubble);

        store.chat.busy = true;
        toggleSend(false);

        let received = 0;   // 已经推进打字机的字数（用来判断是否该显示占位文案）
        let done = null;

        try {
            const res = await fetch('/ai/stream', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': store.token
                },
                body: JSON.stringify({ threadId: store.chat.threadId, userPlan: plan })
            });

            if (res.status === 401) {
                typer.stop();
                onUnauthorized();
                return;
            }
            if (!res.ok || !res.body) {
                throw new Error('AI 服务返回异常（HTTP ' + res.status + '）');
            }

            const reader = res.body.getReader();
            const decoder = new TextDecoder('utf-8');
            let buffer = '';

            while (true) {
                const chunk = await reader.read();
                if (chunk.done) break;
                buffer += decoder.decode(chunk.value, { stream: true });

                let idx;
                while ((idx = buffer.indexOf('\n\n')) >= 0) {
                    const block = buffer.slice(0, idx);
                    buffer = buffer.slice(idx + 2);
                    const evt = parseSseBlock(block);
                    if (!evt) continue;

                    if (evt.event === 'progress') {
                        if (!received) bubble.textContent = `AI 正在规划行程… ${evt.data.elapsed || 0}s`;
                    } else if (evt.event === 'delta') {
                        if (!received) bubble.textContent = '';
                        const piece = (evt.data && evt.data.t) || '';
                        received += piece.length;
                        typer.push(piece);
                    } else if (evt.event === 'done') {
                        done = evt.data;
                    } else if (evt.event === 'error') {
                        throw new Error((evt.data && evt.data.message) || 'AI 服务异常');
                    }
                }
            }

            if (done && done.threadId) store.chat.threadId = done.threadId;

            if (!received) {
                const fallback = (done && done.answer) || '（AI 没有返回内容）';
                typer.push(fallback);
            }

            // 文字还在慢慢吐，但可以立刻发下一条
            store.chat.busy = false;
            toggleSend(true);

            typer.finish(() => {
                bubble.classList.remove('typing');
                if (done) renderChatMeta(row, done, plan);
                chatScrollToEnd();
            });
        } catch (e) {
            typer.stop();
            bubble.classList.remove('typing');
            bubble.classList.add('bubble-error');
            bubble.textContent = '❌ ' + (e.message || 'AI 服务异常');
            if (/agent/i.test(e.message || '')) {
                bubble.textContent += '\n\n（提示：AI 规划依赖本机 8000 端口的 Python agent 服务，先启动它再用这个功能）';
            }
        } finally {
            store.chat.busy = false;
            toggleSend(true);
        }
    }

    function renderChatMeta(row, done, plan) {
        const meta = document.createElement('div');
        meta.className = 'bubble-meta';

        if (done.userSite) meta.insertAdjacentHTML('beforeend', `<span class="tag">📍 ${esc(done.userSite)}</span>`);
        if (done.userMoney != null) meta.insertAdjacentHTML('beforeend', `<span class="tag money">💰 ${esc(done.userMoney)}</span>`);

        if (done.interrupt) {
            meta.insertAdjacentHTML('beforeend', '<span class="hint">AI 还需要补充信息，继续聊即可</span>');
        } else if (done.chatId) {
            const btn = document.createElement('button');
            btn.className = 'btn-primary';
            btn.style.width = 'auto';
            btn.style.padding = '9px 16px';
            btn.textContent = '📤 发布到社区';
            btn.addEventListener('click', () => openPublish(done.chatId, plan));
            meta.appendChild(btn);
        }

        row.appendChild(meta);
        chatScrollToEnd();
    }

    function openPublish(chatId, suggested) {
        const modal = $('#publish');
        modal.classList.remove('hidden');
        const input = $('#in-publish');
        input.value = suggested || '';
        modal.dataset.chatId = chatId;
        setTimeout(() => input.focus(), 50);
    }

    async function doPublish() {
        const modal = $('#publish');
        const chatId = Number(modal.dataset.chatId);
        const content = $('#in-publish').value.trim();
        if (!content) return toast('写一句标题或感受吧');

        const btn = $('#btn-publish-ok');
        btn.disabled = true;
        try {
            await api('/post/add', { method: 'POST', body: { chatId, postContent: content } });
            modal.classList.add('hidden');
            toast('发布成功');
            switchView('feed');
            loadFeed(true);
        } catch (e) {
            toast(e.message);
        } finally {
            btn.disabled = false;
        }
    }

    // ==================== 通知 ====================
    async function refreshBadge() {
        if (!store.token) return;
        try {
            const count = await api('/notification/count');
            const badge = $('#badge');
            const n = Number(count || 0);
            badge.textContent = n > 99 ? '99+' : String(n);
            badge.classList.toggle('hidden', n <= 0);
        } catch (e) {
            /* 忽略：不影响主流程 */
        }
    }

    async function loadNotifications() {
        const list = $('#msg-list');
        list.innerHTML = '<div class="empty">加载中…</div>';
        try {
            const data = await api('/notification/all');
            const items = data || [];
            $('#msg-empty').classList.toggle('hidden', items.length > 0);

            list.innerHTML = items.map((n) => `
                <div class="msg-item ${n.isRead ? 'read' : ''}" data-post="${n.postId || ''}">
                    <span class="dot"></span>
                    <div class="msg-body">
                        <p>${esc(n.content)}</p>
                        <span>${esc(fmtTime(n.createdAt))}</span>
                    </div>
                </div>`).join('');
        } catch (e) {
            list.innerHTML = `<div class="empty">${esc(e.message)}</div>`;
        }
    }

    async function markAllRead() {
        try {
            await api('/notification/readAll', { method: 'PUT' });
            toast('已全部标记为已读');
            await loadNotifications();
            await refreshBadge();
        } catch (e) {
            toast(e.message);
        }
    }

    // ==================== 我的 ====================
    async function loadMyPosts() {
        const list = $('#my-list');
        list.innerHTML = '<div class="empty">加载中…</div>';
        try {
            const data = await api('/post/my?page=1&size=20');
            const items = (data && data.list) || [];
            store.myPosts = items;

            $('#me-sub').textContent = `我的帖子 ${(data && data.total) || 0} 篇`;
            $('#my-empty').classList.toggle('hidden', items.length > 0);
            list.innerHTML = items.map(cardHtml).join('');
        } catch (e) {
            list.innerHTML = `<div class="empty">${esc(e.message)}</div>`;
        }
    }

    // ==================== 历史会话 ====================
    async function openHistory() {
        const sheet = $('#history');
        sheet.classList.remove('hidden');
        const box = $('#history-list');
        box.innerHTML = '<div class="empty">加载中…</div>';

        try {
            const data = await api('/ai/threads');
            const items = data || [];
            if (!items.length) {
                box.innerHTML = '<div class="empty">还没有历史会话<br>去和 AI 聊一句就有记录了</div>';
                return;
            }
            box.innerHTML = items.map((t) => `
                <div class="thread-item" data-thread="${esc(t.threadId)}">
                    <div class="thread-main">
                        <b>${esc(t.site || '未定目的地')}</b>
                        <span>${esc(fmtTime(t.lastAt))} · ${t.rounds || 0} 轮对话</span>
                    </div>
                    <span class="thread-badge">载入</span>
                </div>`).join('');
        } catch (e) {
            box.innerHTML = `<div class="empty">${esc(e.message)}</div>`;
        }
    }

    async function loadThread(threadId) {
        const box = $('#history-list');
        box.innerHTML = '<div class="empty">加载中…</div>';

        try {
            const data = await api('/ai/threads/' + encodeURIComponent(threadId) + '/history');
            store.chat.threadId = threadId;
            stopAllTypers();

            const chatBox = $('#chat-list');
            chatBox.innerHTML = '';

            if (data.partial) {
                chatBox.insertAdjacentHTML('beforeend',
                    '<div class="empty" style="padding:14px 8px;font-size:12.5px">' +
                    '这是早期会话，只保留了 AI 的回复（当时还没记录你的提问）</div>');
            }

            (data.messages || []).forEach((m) => {
                appendBubble(m.role === 'user' ? 'me' : 'ai', m.content);
            });

            if (data.pending) {
                chatBox.insertAdjacentHTML('beforeend',
                    '<div class="empty" style="padding:8px;font-size:12.5px">' +
                    '该会话还差一些信息，接着发送就能继续规划</div>');
            }

            if (data.site || data.money) {
                const meta = document.createElement('div');
                meta.className = 'bubble-row';
                meta.innerHTML = '<div class="bubble-meta">' +
                    (data.site ? `<span class="tag">📍 ${esc(data.site)}</span>` : '') +
                    (data.money != null ? `<span class="tag money">💰 ${esc(data.money)}</span>` : '') +
                    '</div>';
                chatBox.appendChild(meta);
            }

            $('#history').classList.add('hidden');
            toast('已载入会话，可以接着聊');
            chatScrollToEnd();
        } catch (e) {
            box.innerHTML = `<div class="empty">${esc(e.message)}</div>`;
        }
    }

    // ==================== 事件绑定 ====================
    function bindEvents() {
        // 登录 / 注册
        $('#tab-login').addEventListener('click', () => setAuthMode('login'));
        $('#tab-register').addEventListener('click', () => setAuthMode('register'));
        $('#btn-submit').addEventListener('click', submitAuth);
        $('#in-pass').addEventListener('keydown', (e) => { if (e.key === 'Enter') submitAuth(); });
        $('#in-confirm').addEventListener('keydown', (e) => { if (e.key === 'Enter') submitAuth(); });

        // 退出
        $('#btn-logout').addEventListener('click', logout);

        // 底部导航
        $$('.tabbar button').forEach((btn) => {
            btn.addEventListener('click', () => switchView(btn.dataset.view));
        });

        // 排序 / 搜索 / 加载更多
        $$('#sort-seg button').forEach((btn) => {
            btn.addEventListener('click', () => {
                $$('#sort-seg button').forEach((b) => b.classList.toggle('active', b === btn));
                store.feed.sort = btn.dataset.sort;
                loadFeed(true);
            });
        });
        $('#btn-search').addEventListener('click', () => {
            store.feed.keyword = $('#in-search').value.trim();
            loadFeed(true);
        });
        $('#in-search').addEventListener('keydown', (e) => {
            if (e.key === 'Enter') $('#btn-search').click();
        });
        $('#btn-more').addEventListener('click', () => {
            store.feed.page += 1;
            loadFeed(false);
        });

        // 信息流事件委托
        $('#feed-list').addEventListener('click', (e) => {
            const ai = e.target.closest('.post-ai');
            if (ai) {
                ai.classList.toggle('expanded');
                return;
            }
            const btn = e.target.closest('.act');
            if (!btn) return;
            const id = btn.dataset.id;
            if (btn.dataset.action === 'like') toggleLike(id, btn);
            if (btn.dataset.action === 'comment') openDetail(id);
        });

        // 我的帖子
        $('#my-list').addEventListener('click', (e) => {
            const btn = e.target.closest('.act');
            if (!btn) return;
            const id = btn.dataset.id;
            if (btn.dataset.action === 'like') toggleLike(id, btn);
            if (btn.dataset.action === 'comment') openDetail(id);
        });

        // 详情抽屉
        $('#detail').addEventListener('click', (e) => {
            if (e.target.dataset.close !== undefined || e.target.closest('[data-close]')) {
                $('#detail').classList.add('hidden');
                return;
            }
            const btn = e.target.closest('[data-action="send-comment"]');
            if (btn) sendComment(btn.dataset.id);
        });
        $('#detail').addEventListener('keydown', (e) => {
            if (e.key === 'Enter' && e.target.id === 'in-comment') {
                const btn = $('#detail [data-action="send-comment"]');
                if (btn) sendComment(btn.dataset.id);
            }
        });

        // AI 对话
        $('#btn-send').addEventListener('click', sendPlan);
        $('#in-chat').addEventListener('keydown', (e) => {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                sendPlan();
            }
        });
        $('#in-chat').addEventListener('input', (e) => {
            e.target.style.height = 'auto';
            e.target.style.height = Math.min(120, e.target.scrollHeight) + 'px';
        });
        $('#btn-new-chat').addEventListener('click', () => {
            stopAllTypers();
            store.chat.threadId = null;
            $('#chat-list').innerHTML = '';
            toast('已开始新对话');
        });
        $('#btn-history').addEventListener('click', openHistory);

        // 历史会话抽屉
        $('#history').addEventListener('click', (e) => {
            if (e.target.dataset.close !== undefined || e.target.closest('[data-close]')) {
                $('#history').classList.add('hidden');
                return;
            }
            const item = e.target.closest('.thread-item');
            if (item && item.dataset.thread) loadThread(item.dataset.thread);
        });

        // 发布弹层
        $('#publish').addEventListener('click', (e) => {
            if (e.target.dataset.close !== undefined || e.target.closest('[data-close]')) {
                $('#publish').classList.add('hidden');
            }
        });
        $('#btn-publish-ok').addEventListener('click', doPublish);

        // 通知
        $('#btn-readall').addEventListener('click', markAllRead);
        $('#msg-list').addEventListener('click', (e) => {
            const item = e.target.closest('.msg-item');
            if (!item || !item.dataset.post) return;
            openDetail(item.dataset.post);
        });
    }

    // ==================== 启动 ====================
    function boot() {
        bindEvents();
        setAuthMode('login');

        if (store.token && store.user) {
            showApp();
        } else {
            showAuth();
        }
    }

    document.addEventListener('DOMContentLoaded', boot);
})();
