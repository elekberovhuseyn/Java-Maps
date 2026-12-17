package com.huseynelekber.javamaps.view;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.room.Room;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.snackbar.Snackbar;
import com.huseynelekber.javamaps.R;
import com.huseynelekber.javamaps.databinding.ActivityMapsBinding;
import com.huseynelekber.javamaps.model.Place;
import com.huseynelekber.javamaps.roomdb.PlaceDao;
import com.huseynelekber.javamaps.roomdb.PlaceDatabase;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback, GoogleMap.OnMapLongClickListener {

    private GoogleMap mMap;
    private ActivityMapsBinding binding;
    ActivityResultLauncher<String> permissionLauncher;
    LocationManager locationManager;
    LocationListener locationListener;
   SharedPreferences sharedPreferences;
   boolean info;
   PlaceDatabase db;
   PlaceDao placeDao;

   Double selectedlatitude;
   Double selectedlongitude;
   private CompositeDisposable compositeDisposable = new CompositeDisposable();
   Place selectedPlace;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
        registerLauncher();

        sharedPreferences = this.getSharedPreferences("com.huseynelekber.javamaps" , MODE_PRIVATE);
        info = false;

        db = Room.databaseBuilder(getApplicationContext() , PlaceDatabase.class , "Places").build();
        placeDao = db.placeDao();

        selectedlatitude = 0.0;
        selectedlongitude = 0.0;

        binding.savebutton.setEnabled(false);







    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setOnMapLongClickListener(this);

        Intent intent = getIntent();
        String intentInfo = intent.getStringExtra("info");


        if (intentInfo.equals("new")){

            binding.deletebutton.setVisibility(View.GONE);
            binding.savebutton.setVisibility(View.VISIBLE);


            locationManager = (LocationManager) this.getSystemService(Context.LOCATION_SERVICE);
            locationListener = new LocationListener() {
                @Override
                public void onLocationChanged(@NonNull Location location) {

                    //Eyni zamanda bunu da edə bilirik.

                    info = sharedPreferences.getBoolean("info" , false);
                    if (!info){
                        LatLng userLocation = new LatLng(location.getLatitude(), location.getLongitude());
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLocation, 17));
                        sharedPreferences.edit().putBoolean("info" , true);
                    }
                }
            };
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.ACCESS_FINE_LOCATION)) {
                    Snackbar.make(binding.getRoot(), "Permission needed for gallery!", Snackbar.LENGTH_INDEFINITE).setAction("Give permission ", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            //request permission
                            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
                        }
                    }).show();
                } else {
                    //request permission
                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);

                }
            } else {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);

                Location lastLocation = new Location(locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER));
                if (lastLocation != null){
                    LatLng lastUserLocation = new LatLng(lastLocation.getLatitude() , lastLocation.getLongitude());
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(lastUserLocation , 17));
                }

                //Bunu da edə bilirik , onLocationChanged'in alttındakını da. Amma bu daha əlverişlidi.
                mMap.setMyLocationEnabled(true);


            }

        }else{
            mMap.clear();

            selectedPlace =  (Place)intent.getSerializableExtra("place");
            LatLng latLng =  new LatLng(selectedPlace.latitude , selectedPlace.longitude);
            mMap.addMarker(new MarkerOptions().position(latLng).title(selectedPlace.name));
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng , 17));

            binding.placename.setText(selectedPlace.name);
            binding.savebutton.setVisibility(View.GONE);
            binding.deletebutton.setVisibility(View.VISIBLE);

        }
    }
    private void registerLauncher (){
        permissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), new ActivityResultCallback<Boolean>() {
            @Override
            public void onActivityResult(Boolean result) {
                if (result){
                    if (ContextCompat.checkSelfPermission(MapsActivity.this , Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED){
                        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);

                        Location lastLocation = new Location(locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER));
                        if (lastLocation != null){
                            LatLng lastUserLocation = new LatLng(lastLocation.getLatitude() , lastLocation.getLongitude());
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(lastUserLocation , 17));
                        }

                    }

                }else {
                    Toast.makeText(MapsActivity.this , "Permission needed!" , Toast.LENGTH_LONG ).show();
                }

            }
        });
    }


    @Override
    public void onMapLongClick(@NonNull LatLng latLng) {
        mMap.clear();
        mMap.addMarker(new MarkerOptions().position(latLng));

        selectedlatitude = latLng.latitude;
        selectedlongitude = latLng.longitude;

        binding.savebutton.setEnabled(true);


    }

    public void save (View view){

        Place place = new Place(binding.placename.getText().toString() , selectedlatitude , selectedlongitude);
        //placeDao.insert(place).observeOn(Schedulers.io()).subscribe()

        compositeDisposable.add(placeDao.insert(place)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(MapsActivity.this :: handleResponse)

        );


    }
    public void delete(View view ){
        AlertDialog.Builder alert = new AlertDialog.Builder(this);
        alert.setTitle("Are you sure?");
        alert.setMessage("Are you sure to delete the place?");
        alert.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        compositeDisposable.add(placeDao.delete(selectedPlace)
                                .subscribeOn(Schedulers.io())
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe(MapsActivity.this::handleResponse)
                        );
                    }
                });
        alert.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        }).show();



    }

    private void handleResponse (){

        Intent intent = new Intent(MapsActivity.this , MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        compositeDisposable.clear();
    }
}