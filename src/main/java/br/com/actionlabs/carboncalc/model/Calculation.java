package br.com.actionlabs.carboncalc.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Document(collection = "calculation")
public class Calculation {
    @Id
    private String id;
    private String name;
    private String email;
    private String phoneNumber;
    private String uf;
    private int energyConsumption;
    private List<Transportation> transportation;
    private int solidWasteTotal;
    private double recyclePercentage;
}
