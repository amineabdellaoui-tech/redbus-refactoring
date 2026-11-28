package com.redbus.payment;
public class UserUpiPayResponse extends Thread{
    UpiPay p;
    public UserUpiPayResponse(UpiPay p){
        this.p=p;
        start();
    }
    public void run(){
            synchronized(p){
            p.get();
            }
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
    }
}
