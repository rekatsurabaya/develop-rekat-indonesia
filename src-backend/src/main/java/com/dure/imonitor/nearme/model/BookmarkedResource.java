package com.dure.imonitor.nearme.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Document(collection = "bookmarked_resources")
public class BookmarkedResource {

    @Id
    private Long id;

    @NotNull
    private Long userId;

    @NotNull
    private Long resourceId;

    private Date createdAt = new Date();
}
