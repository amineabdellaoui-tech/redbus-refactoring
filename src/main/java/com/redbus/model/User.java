package com.redbus.model;

public class User {
    private final String userName;
    private final String passWord;
    private final String userId;
    private final String email;
    private final long phoneNum;
    private final Ticket[] tickets = new Ticket[2];
    private int ticketCount = 0;

    public User(String userName, String passWord, String userId, String email, long phoneNum) {
        this.userName = userName;
        this.passWord = passWord;
        this.userId = userId;
        this.email = email;
        this.phoneNum = phoneNum;
    }

    public boolean checkCredentials(String userName, String passWord) {
        return userName.equals(this.userName) && passWord.equals(this.passWord);
    }

    public String getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getEmail() { return email; }
    public long getPhoneNum() { return phoneNum; }

    public int getTicketCount() {
        return ticketCount;
    }

    public void setTicketCount(int ticketCount) {
        this.ticketCount = ticketCount;
    }

    public Ticket[] getTickets() {
        return tickets;
    }

    public void addTicket(Ticket t) {
        if (ticketCount < tickets.length) {
            this.tickets[ticketCount++] = t;
        } else {
            System.out.println("Cannot add ticket. User ticket limit reached (2).");
        }
    }

    public void removeTicket(Ticket t) {
        for (int i = 0; i < tickets.length; i++) {
            if (tickets[i] == t) {
                // shift the next tickets left so there is no hole
                for (int j = i; j < ticketCount - 1; j++) {
                    tickets[j] = tickets[j + 1];
                }
                tickets[ticketCount - 1] = null;
                ticketCount--;
                return;
            }
        }
    }

    public void viewBookings() {
        if (ticketCount == 0) {
            System.out.println("\nNo bookings found.");
            return;
        }
        System.out.println("\n--- YOUR BOOKINGS (" + ticketCount + ") ---");
        for (int i = 0; i < ticketCount; i++) {
            if (tickets[i] != null) {
                tickets[i].showTicket();
            }
        }
    }
}
