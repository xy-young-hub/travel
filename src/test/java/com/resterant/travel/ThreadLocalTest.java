package com.resterant.travel;

import ch.qos.logback.classic.pattern.ClassOfCallerConverter;

public class ThreadLocalTest
{
    private static ThreadLocal<String> local =  new ThreadLocal<>();
    public  static void main(String[] args)
    {
        local.set("Main Message");

        Thread thread = new Thread();
        thread.start();
        local.get();
        System.out.println(local.get());
    }

}
class MyThread extends Thread
{
    @Override
    public void run()
    {
       System.out.println(Thread.currentThread().getName());
    }
}