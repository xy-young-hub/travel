-- 修改chat表字段长度
ALTER TABLE chat 
MODIFY COLUMN usermessage VARCHAR(2000),
MODIFY COLUMN aireply VARCHAR(2000);
