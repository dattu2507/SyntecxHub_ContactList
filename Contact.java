package com.example.contactlistapp;

public class Contact {
    private final String name;
    private final String phone;
    private final String email;
    private final int avatarResId;
    private final int avatarColor;
    private final String photoUri;

    public Contact(String name, String phone, String email, int avatarResId, int avatarColor, String photoUri) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.avatarResId = avatarResId;
        this.avatarColor = avatarColor;
        this.photoUri = photoUri;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public int getAvatarResId() {
        return avatarResId;
    }

    public int getAvatarColor() {
        return avatarColor;
    }

    public String getPhotoUri() {
        return photoUri;
    }
}
