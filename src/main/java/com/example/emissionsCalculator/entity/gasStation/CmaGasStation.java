package com.example.emissionsCalculator.entity.gasStation;

import jakarta.persistence.*;
import lombok.Data;

/**
 * <b>What it is:</b> Entity JPA of persistence of the stations e prices of the CMA (Competition and Markets Authority).
 * <b>What it is for:</b> Mapping the 'cma_gas_stations' table in the PostgreSQL database to store official price reports and hourly data.
 * <b>Where it came from:</b> UK CMA government report in CSV ('UpdatedFuelPrice-1791298800051.csv').
 */
@Data
@Entity
@Table(name = "cma_gas_stations")
public class CmaGasStation {

    /** Primary key gerada automaticamente by the database. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Timestamp of the station's last update in the report. */
    private String forecourtUpdateTimestamp;

    /** Unique identifier of the station node in the government system (unique and required). */
    @Column(unique = true, nullable = false)
    private String nodeId;

    /** Commercial / trading name of the station. */
    private String tradingName;

    /** Name of the oil brand. */
    private String brandName;

    /** Indicador if o station fica numa autoestrada (Motorway). */
    private Boolean isMotorwayServiceStation;

    /** Indicador if o station pertence a a supermercado. */
    private Boolean isSupermarketServiceStation;

    /** Public telephone of the establishment. */
    private String publicPhoneNumber;

    /** Temporary closure indicator. */
    private Boolean temporaryClosure;

    /** Indicador of fecho permanente. */
    private Boolean permanentClosure;

    /** Definitive closure date (if applicable). */
    private String permanentClosureDate;

    // Location
    /** British postcode. */
    private String postcode;

    /** First line of the physical address. */
    @Column(length = 500)
    private String addressLine1;

    /** Second line of the physical address. */
    private String addressLine2;

    /** City. */
    private String city;

    /** Condado / Estado. */
    private String county;

    /** Country. */
    private String country;

    /** Coordenada geographic of Latitude. */
    private Double latitude;

    /** Coordenada geographic of Longitude. */
    private Double longitude;

    // Prices e Timestamps of Fuels
    /** Price of gasolina E5 (in pence). */
    private Double fuelPriceE5;
    private String priceSubmissionTimestampE5;
    private String priceChangeEffectiveTimestampE5;

    /** Price of gasolina E10 (in pence). */
    private Double fuelPriceE10;
    private String priceSubmissionTimestampE10;
    private String priceChangeEffectiveTimestampE10;

    /** Price of Diesel B7 Standard (in pence). */
    private Double fuelPriceB7S;
    private String priceSubmissionTimestampB7S;
    private String priceChangeEffectiveTimestampB7S;

    /** Price of Diesel B7 Premium (in pence). */
    private Double fuelPriceB7P;
    private String priceSubmissionTimestampB7P;
    private String priceChangeEffectiveTimestampB7P;

    /** Price of Biodiesel B10 (in pence). */
    private Double fuelPriceB10;
    private String priceSubmissionTimestampB10;
    private String priceChangeEffectiveTimestampB10;

    /** Price of Hydrotreated Vegetable Oil (HVO) (in pence). */
    private Double fuelPriceHVO;
    private String priceSubmissionTimestampHVO;
    private String priceChangeEffectiveTimestampHVO;

    // Opening Hours
    private String mondayOpenTime;
    private String mondayCloseTime;
    private Boolean mondayIs24Hours;

    private String tuesdayOpenTime;
    private String tuesdayCloseTime;
    private Boolean tuesdayIs24Hours;

    private String wednesdayOpenTime;
    private String wednesdayCloseTime;
    private Boolean wednesdayIs24Hours;

    private String thursdayOpenTime;
    private String thursdayCloseTime;
    private Boolean thursdayIs24Hours;

    private String fridayOpenTime;
    private String fridayCloseTime;
    private Boolean fridayIs24Hours;

    private String saturdayOpenTime;
    private String saturdayCloseTime;
    private Boolean saturdayIs24Hours;

    private String sundayOpenTime;
    private String sundayCloseTime;
    private Boolean sundayIs24Hours;

    private String bankHolidayOpenTime;
    private String bankHolidayCloseTime;
    private Boolean bankHolidayIs24Hours;

    // Comodidades (Amenities)
    private Boolean adbluePumps;
    private Boolean adbluePackaged;
    private Boolean lpgPumps;
    private Boolean carWash;
    private Boolean airPumpOrScreenwash;
    private Boolean waterFilling;
    private Boolean twentyFourHourFuel;
    private Boolean customerToilets;
}