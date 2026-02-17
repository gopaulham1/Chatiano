package com.example.chatabroad;

 class NewMessages {

    private String from, type, time , date, name, filename, group, messageId;
    String message;

    NewMessages(){};

    NewMessages(String from, String name, String message, String date, String time, String type, String group, String messageId, String filename) {
        this.message = message;
        this.type = type;
        this.time = time;
        this.date = date;
        this.name = name;
        this.from = from;
        this.filename = filename;
        this.group = group;
        this.messageId = messageId;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTime() {
        return time;
    }

    public String getDate() {
        return date;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFilename() {
        return filename;
    }

    public String getGroup() {
        return group;
    }

    public String getMessageId() {
        return messageId;
    }
}
