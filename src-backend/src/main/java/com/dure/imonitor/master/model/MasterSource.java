package com.dure.imonitor.master.model;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Document(collection = "master_source")
public class MasterSource {

    @Id
    @Indexed
    private String id;

    @Indexed(unique = true)
    String masterSource;

    String dataSource;

    String communityId;

    private Boolean isActive = Boolean.TRUE;
}
