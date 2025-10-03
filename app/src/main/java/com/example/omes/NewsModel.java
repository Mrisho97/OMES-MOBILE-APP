package com.example.omes;

public class NewsModel {
    String id;
    String photo;
    String heading;
    String description;
    String author;
    String positionOfAuthor;
    String dateCreated;
    String dateEdited;

    public NewsModel(String photo, String id, String heading, String description, String author, String positionOfAuthor, String dateCreated, String dateEdited) {
        this.photo = photo;
        this.id = id;
        this.heading = heading;
        this.description = description;
        this.author = author;
        this.positionOfAuthor = positionOfAuthor;
        this.dateCreated = dateCreated;
        this.dateEdited = dateEdited;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getHeading() {
        return heading;
    }

    public void setHeading(String heading) {
        this.heading = heading;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getPositionOfAuthor() {
        return positionOfAuthor;
    }

    public void setPositionOfAuthor(String positionOfAuthor) {
        this.positionOfAuthor = positionOfAuthor;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public String getDateEdited() {
        return dateEdited;
    }

    public void setDateEdited(String dateEdited) {
        this.dateEdited = dateEdited;
    }
}
