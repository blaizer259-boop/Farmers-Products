package com.example.signuplogin;

public class HelperClass{
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public HelperClass(String password, String username) {
        this.password = password;
        this.username = username;
    }

    public HelperClass() {
    }

    String name, username, password;
}