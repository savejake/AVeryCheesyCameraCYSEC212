package com.example.homework2;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    ImageView displayImage;
    Button pictureButton, saveButton;
    Bitmap smileForTheCamera = null;

    static final int greatShot = 1001;
    static final int keepThatOne = 2002;
    static final int canWePostThis = 3003;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        displayImage = findViewById(R.id.PhotoDisplay);
        pictureButton = findViewById(R.id.TakePicture);
        saveButton = findViewById(R.id.SavePicture);
    }

    public void SayCheese(View view) {
        if (checkSelfPermission(Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{Manifest.permission.CAMERA},
                    canWePostThis
            );
            return;
        }

        Intent pictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(pictureIntent,greatShot);
    }

    public void StoreCheese(View view) {
        if (smileForTheCamera == null) {
            Toast.makeText(this,"ERROR: Picture not found. Take one first.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q &&
                checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    keepThatOne
            );
            return;
        }
        MediaStore.Images.Media.insertImage(
                getContentResolver(),
                smileForTheCamera,
                "MyPhoto",
                "Taken with Homework2 App"
        );
        Toast.makeText(this,"Image successfully saved to gallery.", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestMe, int resultMe, Intent data) {
        super.onActivityResult(requestMe,resultMe,data);

        if (requestMe == greatShot && resultMe == RESULT_OK && data != null) {
            smileForTheCamera = (Bitmap) data.getExtras().get("data");
            displayImage.setImageBitmap(smileForTheCamera);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == keepThatOne) {
            if (grantResults.length > 0 &&
                    grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                StoreCheese(null);
            } else {
                Toast.makeText(this, "ERROR: Permission failed/denied.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}