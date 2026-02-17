package com.example.chatabroad;

    class Contacts {

    private String name, status, image, phone, uid, password = "x", country;
    private int command;

    Contacts(){}

    Contacts(String name, String status, String image) {
        this.name = name;
        this.status = status;
        this.image = image;
    }

        Contacts(String name, String status, String image, String country, String uid) {
            this.name = name;
            this.status = status;
            this.image = image;
            this.country = country;
            this.uid = uid;
        }

        Contacts(String name, String status, String image, String uid) {
            this.name = name;
            this.status = status;
            this.image = image;
            this.uid = uid;
        }

        Contacts(String name, String status, String image, String uid, String phone, String password) {
            this.name = name;
            this.status = status;
            this.image = image;
            this.uid = uid;
            this.phone = phone;
            this.password = password;
        }

    Contacts(String name,String image, String phone, int command, String uid) {
        this.name = name;
        this.image = image;
        this.phone = phone;
        this.command = command;
        this.uid = uid;
    }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public void setUid(String uid) {
            this.uid = uid;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        int getCommand() {
        return command;
    }

    void setCommand(int command) {
        this.command = command;
    }

    String getPhone() {
        return phone;
    }

    public String getUid() {
        return uid;
    }
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    String getStatus() {
        return status;
    }

    public String getImage() {
        return image;
    }

        public void setImage(String image) {
            this.image = image;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }
    }
