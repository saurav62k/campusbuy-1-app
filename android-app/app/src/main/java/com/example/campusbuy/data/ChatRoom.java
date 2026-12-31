package com.example.campusbuy.data;

public class ChatRoom {
    private Product product = new Product();
    private User otherUser = new User();
    private ChatMessage lastMessage = new ChatMessage();

    public ChatRoom() {}

    public ChatRoom(Product product, User otherUser, ChatMessage lastMessage) {
        this.product = product != null ? product : new Product();
        this.otherUser = otherUser != null ? otherUser : new User();
        this.lastMessage = lastMessage != null ? lastMessage : new ChatMessage();
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product != null ? product : new Product();
    }

    public User getOtherUser() {
        return otherUser;
    }

    public void setOtherUser(User otherUser) {
        this.otherUser = otherUser != null ? otherUser : new User();
    }

    public ChatMessage getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(ChatMessage lastMessage) {
        this.lastMessage = lastMessage != null ? lastMessage : new ChatMessage();
    }
}
