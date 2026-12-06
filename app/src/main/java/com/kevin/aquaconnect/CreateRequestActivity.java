package com.kevin.aquaconnect;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CreateRequestActivity extends AppCompatActivity {

    // View Variables
    private RadioGroup rgServiceType, rgUrgency;
    private EditText etDescription, etAddress;
    private Button btnAddPhoto, btnSubmitRequest;
    private ImageView mapsButton;
    private ImageButton ivLogout;

    private String email;

    // Firebase Variables
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private CollectionReference requestsRef;

    // Location Variables
    private FusedLocationProviderClient fusedLocationClient;

    // Background Threading Tools
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());

    // Image Uploading
    private Uri imageUri;
    private String photoUrl = ""; // Holds the Base64 image string saved to Firestore

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_request);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            email = currentUser.getEmail();
        } else {
            email = getIntent().getStringExtra("USER_EMAIL");
        }

        if (email == null || email.isEmpty()) {
            email = "Guest";
            Toast.makeText(this, "Warning: User not logged in", Toast.LENGTH_SHORT).show();
        }

        initViews();
        setupClickListeners();

        db = FirebaseFirestore.getInstance();
        requestsRef = db.collection("service_requests");

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
    }

    private void initViews() {
        rgServiceType = findViewById(R.id.rgServiceType);
        rgUrgency = findViewById(R.id.rgUrgency);
        etDescription = findViewById(R.id.etDescription);
        etAddress = findViewById(R.id.etAddress);
        btnAddPhoto = findViewById(R.id.btnAddPhoto);
        btnSubmitRequest = findViewById(R.id.btnSubmitRequest);
        mapsButton = findViewById(R.id.btnOpenMaps);
        ivLogout = findViewById(R.id.ivLogout);
    }

    private void setupClickListeners() {
        mapsButton.setOnClickListener(v -> checkPermissionAndGetLocation());
        btnAddPhoto.setOnClickListener(this::onAddPhotoClicked);
        btnSubmitRequest.setOnClickListener(v -> submitServiceRequest());
        ivLogout.setOnClickListener(v -> finish());
    }

    // --- LOCATION LOGIC ---

    private void checkPermissionAndGetLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
        } else {
            getCurrentLocation();
        }
    }

    private void getCurrentLocation() {
        Toast.makeText(this, "Detecting your location...", Toast.LENGTH_SHORT).show();
        try {
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    fetchAddressFromCoords(location.getLatitude(), location.getLongitude());
                } else {
                    Toast.makeText(this, "Ensure GPS is on and try moving slightly.", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    private void fetchAddressFromCoords(double lat, double lng) {
        executorService.execute(() -> {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            try {
                List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    String finalAddress = addresses.get(0).getAddressLine(0);
                    mainThreadHandler.post(() -> {
                        etAddress.setText(finalAddress);
                        Toast.makeText(this, "Address updated!", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (IOException e) {
                mainThreadHandler.post(() -> Toast.makeText(this, "Unable to get address. Check internet.", Toast.LENGTH_SHORT).show());
            }
        });
    }

    // --- SUBMIT TO FIRESTORE ---

    private void submitServiceRequest() {
        String description = etDescription.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        if (TextUtils.isEmpty(description)) {
            etDescription.setError("Description is required.");
            return;
        }
        if (TextUtils.isEmpty(address)) {
            etAddress.setError("Address is required.");
            return;
        }

        int selectedServiceTypeId = rgServiceType.getCheckedRadioButtonId();
        if (selectedServiceTypeId == -1) {
            Toast.makeText(this, "Select a service type.", Toast.LENGTH_SHORT).show();
            return;
        }
        RadioButton serviceTypeRadioButton = findViewById(selectedServiceTypeId);
        String serviceType = serviceTypeRadioButton.getText().toString();

        int selectedUrgencyId = rgUrgency.getCheckedRadioButtonId();
        if (selectedUrgencyId == -1) {
            Toast.makeText(this, "Select urgency level.", Toast.LENGTH_SHORT).show();
            return;
        }
        RadioButton urgencyRadioButton = findViewById(selectedUrgencyId);
        String urgency = urgencyRadioButton.getText().toString();

        btnSubmitRequest.setEnabled(false);
        Toast.makeText(this, "Submitting request...", Toast.LENGTH_SHORT).show();

        // Encode image on background thread so UI stays smooth
        executorService.execute(() -> {
            if (imageUri != null) {
                String encoded = encodeImageToBase64(imageUri);
                if (encoded != null) {
                    photoUrl = encoded;
                }
            }

            mainThreadHandler.post(() -> {
                String requestId = requestsRef.document().getId();
                String status = "Pending";

                ServiceRequest request = new ServiceRequest(
                        requestId,
                        email,
                        serviceType,
                        description,
                        address,
                        urgency,
                        photoUrl,
                        status
                );

                requestsRef.document(requestId).set(request)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Request submitted successfully!", Toast.LENGTH_LONG).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            btnSubmitRequest.setEnabled(true);
                            Toast.makeText(this, "Submission Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        });
            });
        });
    }

    private String encodeImageToBase64(Uri uri) {
        try (InputStream inputStream = getContentResolver().openInputStream(uri)) {
            Bitmap original = BitmapFactory.decodeStream(inputStream);
            if (original == null) return null;

            // Scale down proportionally to max 600px so it stays well under Firestore's 1MB limit
            int maxDim = 600;
            int width = original.getWidth();
            int height = original.getHeight();
            float scale = Math.min((float) maxDim / width, (float) maxDim / height);

            Bitmap resized = (scale < 1.0f)
                    ? Bitmap.createScaledBitmap(original, Math.round(width * scale), Math.round(height * scale), true)
                    : original;

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            resized.compress(Bitmap.CompressFormat.JPEG, 70, baos);
            return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation();
        }
    }

    private void onAddPhotoClicked(View v) {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_OPEN_DOCUMENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), 101);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(imageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception e) {
                e.printStackTrace();
            }
            btnAddPhoto.setText("Photo Added (1)");
        }
    }
}