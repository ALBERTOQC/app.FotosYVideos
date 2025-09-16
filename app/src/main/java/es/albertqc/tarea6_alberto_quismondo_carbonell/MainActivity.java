package es.albertqc.tarea6_alberto_quismondo_carbonell;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;
import android.Manifest;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int CAPTURA = 0;
    private static final int REQUEST_STORAGE_PERMISSION = 1;
    private ImageButton video, foto;
    private EditText etNombreImagen, etCarpetaDestino;
    private ImageView imageView;
    private Uri fotoUri;
    private String rutaDefinitiva;
    private final int CAPTURA_IMAGEN = 10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        video = findViewById(R.id.ibHacerVideo);
        foto = findViewById(R.id.ibHacerFoto);
        etNombreImagen = findViewById(R.id.editTextText);
        etCarpetaDestino = findViewById(R.id.editTextText2);
        imageView = findViewById(R.id.imageView);

        //  Comprobar si el dispositivo tiene cámara
        if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            Toast.makeText(this, "Esta aplicación requiere una cámara para funcionar.", Toast.LENGTH_LONG).show();
            foto.setEnabled(false); // Desactiva el botón si no hay cámara
        }

        // Pedir permisos de cámara y almacenamiento si es necesario
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_STORAGE_PERMISSION);
        }


         // Configurar el listener para el botón de video
        video.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, GrabarVideo.class);
                startActivity(intent);
            }
        });

        // Configurar el listener para el botón de foto
        foto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                capturarFoto();
            }
        });
    }

    // Método que inicia la captura de una foto
    private void capturarFoto() {
        Intent hacerFotoIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        // Crear un fichero y obtener su Uri
        File ficheroFoto = null;
        try {
            ficheroFoto = crearFichero();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al crear el archivo", Toast.LENGTH_SHORT).show();
            return;
        }

        // Verificar si se pudo crear el archivo y luego lanzar la cámara
        if (ficheroFoto != null) {
            fotoUri = FileProvider.getUriForFile(this, getApplicationContext().getPackageName() + ".provider", ficheroFoto);
            hacerFotoIntent.putExtra(MediaStore.EXTRA_OUTPUT, fotoUri);
            startActivityForResult(hacerFotoIntent, CAPTURA_IMAGEN);
        }
    }

    // Método que crea el archivo de imagen con un nombre personalizado
    private File crearFichero() throws IOException {
        String nombreImagen = etNombreImagen.getText().toString().trim();
        // Si el nombre está vacío, se crea un nombre por defecto
        if (nombreImagen.isEmpty()) {
            nombreImagen = "IMG_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        }

        // Obtener el nombre de la carpeta desde el EditText
        String nombreCarpeta = etCarpetaDestino.getText().toString().trim();
        if (nombreCarpeta.isEmpty()) {
            nombreCarpeta = "MisFotos"; // Carpeta por defecto
        }

        // Definir el directorio
        File directorioAlmacenaje = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), nombreCarpeta);
        if (!directorioAlmacenaje.exists()) {
            if (!directorioAlmacenaje.mkdirs()) {
                Toast.makeText(this, "Error al crear la carpeta", Toast.LENGTH_SHORT).show();
                return null;
            }
        }

        // Crear el archivo dentro de la carpeta
        File imagen = new File(directorioAlmacenaje, nombreImagen + ".jpg");
        rutaDefinitiva = imagen.getAbsolutePath();
        return imagen;
    }


    // Manejo del resultado de la captura de la foto
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CAPTURA_IMAGEN && resultCode == RESULT_OK) {
            try {
                ImageDecoder.Source source = ImageDecoder.createSource(getContentResolver(), fotoUri);
                Bitmap bitmap = ImageDecoder.decodeBitmap(source);
                imageView.setImageBitmap(bitmap);
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
            addToGallery(); // Asegurar que la imagen se agregue a la galería
            Toast.makeText(this, "Foto guardada en: " + rutaDefinitiva, Toast.LENGTH_LONG).show();
        }
    }

    // Método para agregar la foto a la galería
    public void addToGallery() {
        File f = new File(rutaDefinitiva);
        MediaScannerConnection.scanFile(this, new String[]{f.toString()}, new String[]{"image/jpeg"},
                new MediaScannerConnection.OnScanCompletedListener() {
                    @Override
                    public void onScanCompleted(String path, Uri uri) {
                        runOnUiThread(() ->
                                Toast.makeText(MainActivity.this, "Imagen agregada a la galería", Toast.LENGTH_SHORT).show()
                        );
                    }
                });
    }

    // Manejo de los permisos solicitados
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_STORAGE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permisos concedidos", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Se necesitan permisos para guardar imágenes", Toast.LENGTH_SHORT).show();
            }
        }
    }
}

