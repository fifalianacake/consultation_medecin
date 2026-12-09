package com.consultation.medecin.config;

import framework.config.FrameworkConfig;


public final class AppConfig {

    private static final FrameworkConfig CONFIG = FrameworkConfig.load();

    private AppConfig() {
    }

    public static String get(String key, String defaultValue) {
        return CONFIG.get(key, defaultValue);
    }

    public static String get(String key, String envVariable, String defaultValue) {
        String env = System.getenv(envVariable);
        return env != null && !env.isBlank() ? env : CONFIG.get(key, defaultValue);
    }

    public static long getLong(String key, long defaultValue) {
        return CONFIG.getLong(key, defaultValue);
    }
}
//cretate patient->create autom qr code: use rabbit mQ java sends mssg enters rabbit and program reads mssg and generates qr code and save in /cdn/patien

//paramaetre:temp,tension arterielle,poids,pulse; ordonance:posology,medicament,duree
//table association : consultation,patient,medecin,etablissement mediacle 
//qrcode in virtual host in java project .qr cde points to php 
