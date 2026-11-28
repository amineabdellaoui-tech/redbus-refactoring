package com.redbus.payment;
public class UserUpiPay extends Thread{
        UpiPay p;
        public UserUpiPay(UpiPay p){
            this.p=p;
            start();
        }
    public void run(){
        
            synchronized(p){
            p.put();
            }
            try {
            Thread.sleep(500);
            } catch (InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            }
    }
}
