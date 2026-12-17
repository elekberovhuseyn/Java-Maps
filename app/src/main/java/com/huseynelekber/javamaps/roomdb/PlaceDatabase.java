package com.huseynelekber.javamaps.roomdb;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.huseynelekber.javamaps.model.Place;

@Database(entities = {Place.class}, version = 1)
public abstract class PlaceDatabase extends RoomDatabase {
    public abstract PlaceDao placeDao();
}
