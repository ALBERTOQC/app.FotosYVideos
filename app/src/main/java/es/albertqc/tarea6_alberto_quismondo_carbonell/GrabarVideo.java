package es.albertqc.tarea6_alberto_quismondo_carbonell;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import android.widget.VideoView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class GrabarVideo extends AppCompatActivity {

    private static final int REQUEST_PERMISSIONS = 100;
    VideoView video;
    ImageButton rec;
    EditText duracionEditText;
    CheckBox calidadCheckBox;
    Button inicio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grabar_video);

        video = findViewById(R.id.videoView);
        rec = findViewById(R.id.ibRec);
        duracionEditText = findViewById(R.id.editTextNumber);
        calidadCheckBox = findViewById(R.id.checkBox);
        inicio = findViewById(R.id.btnInicio);

        verificarPermisos(); // Verificar permisos al iniciar

        // Listener para el botón de inicio (para volver a MainActivity)
        inicio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(GrabarVideo.this, MainActivity.class);
                startActivity(intent);
                finish(); // Finalizar la actividad actual para que no quede en la pila de actividades
            }
        });

        // Listener para el botón de grabación de video
        rec.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (tienePermisos()) {
                    String duracionTexto = duracionEditText.getText().toString().trim(); // Obtener texto de duración y eliminar espacios en blanco

                    int duracion = 0; // Valor por defecto (sin límite)
                    if (!duracionTexto.isEmpty()) { // Si el usuario ingresó un valor, lo convertimos a entero
                        duracion = Integer.parseInt(duracionTexto);
                    }

                    boolean calidadAlta = calidadCheckBox.isChecked(); // Obtener el estado del CheckBox

                    if (calidadAlta) {
                        Toast.makeText(GrabarVideo.this, "Grabación en calidad alta", Toast.LENGTH_SHORT).show();
                    }

                    iniciarGrabacion(duracion, calidadAlta); // Llamar al método con la duración seleccionada
                } else {
                    solicitarPermisos();
                }
            }
        });

    }

    // Verificar si los permisos necesarios están concedidos
    private boolean tienePermisos() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    // Solicitar permisos de cámara y grabación de audio
    private void solicitarPermisos() {
        ActivityCompat.requestPermissions(this, new String[]{
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO
        }, REQUEST_PERMISSIONS);
    }
    // Verificar permisos al iniciar la actividad
    private void verificarPermisos() {
        if (!tienePermisos()) {
            solicitarPermisos();
        }
    }

    // Manejar la respuesta de la solicitud de permisos
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSIONS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                    grantResults.length > 1 && grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permisos concedidos", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Se requieren permisos para grabar video", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Iniciar la grabación del video con los parámetros de duración y calidad
    private void iniciarGrabacion(int duracion, boolean calidadAlta) {
        Intent intent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_VIDEO_QUALITY, calidadAlta ? 1 : 0); // 1 para alta calidad, 0 para baja

        if (duracion > 0) { // Solo establecer límite si el usuario ingresó un tiempo
            intent.putExtra(MediaStore.EXTRA_DURATION_LIMIT, duracion);
        }

        if (intent.resolveActivity(getPackageManager()) != null) {
            grabarVideoLauncher.launch(intent);
        } else {
            Toast.makeText(this, "No se encontró una aplicación para grabar video", Toast.LENGTH_SHORT).show();
        }
    }



    // Lanzar el intent para grabar el video
    private final ActivityResultLauncher<Intent> grabarVideoLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri videoUri = result.getData().getData();
                    if (videoUri != null) {
                        video.setVideoURI(videoUri); // Mostrar el video grabado en el VideoView
                        video.start(); // Iniciar la reproducción del video
                    } else {
                        Toast.makeText(this, "No se pudo obtener el video", Toast.LENGTH_SHORT).show();
                    }
                }
            });
}

