package com.redbus.payment;

// adapter for the old UPI gateway
public class UpiPayment implements PaymentMethod {

    private final String upiId;

    public UpiPayment(String upiId) {
        this.upiId = upiId;
    }

    @Override
    public String name() {
        return "Upi Payment";
    }

    @Override
    public boolean pay(double amount) {
        UpiGatewaySimulator gateway = new UpiGatewaySimulator(amount, upiId);
        RequestThread request = new RequestThread(gateway);
        ResponseThread response = new ResponseThread(gateway);
        request.start();
        response.start();
        try {
            request.join();
            response.join();
        } catch (InterruptedException e) {
            return false;
        }
        return gateway.isPaid();
    }

    // same 2 threads as before, but started here and not in their constructor
    private static class RequestThread extends Thread {
        private final UpiGatewaySimulator gateway;

        RequestThread(UpiGatewaySimulator gateway) {
            this.gateway = gateway;
        }

        @Override
        public void run() {
            try {
                gateway.put();
            } catch (InterruptedException e) {
                System.out.println("payment request interrupted");
            }
        }
    }

    private static class ResponseThread extends Thread {
        private final UpiGatewaySimulator gateway;

        ResponseThread(UpiGatewaySimulator gateway) {
            this.gateway = gateway;
        }

        @Override
        public void run() {
            try {
                gateway.get();
            } catch (InterruptedException e) {
                System.out.println("payment response interrupted");
            }
        }
    }
}
