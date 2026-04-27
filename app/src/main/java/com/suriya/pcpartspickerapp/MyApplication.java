package com.suriya.pcpartspickerapp;

import android.app.Application;

import io.realm.Realm;
import io.realm.RealmConfiguration;

public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize MongoDB Realm
        Realm.init(this);
        RealmConfiguration config = new RealmConfiguration.Builder()
                .name("pcparts.realm")
                .schemaVersion(2)
                .deleteRealmIfMigrationNeeded()
                .allowWritesOnUiThread(true)
                .build();
        Realm.setDefaultConfiguration(config);
    }
}
