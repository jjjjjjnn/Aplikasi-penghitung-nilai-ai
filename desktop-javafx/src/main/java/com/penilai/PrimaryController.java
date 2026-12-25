package com.penilai;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class PrimaryController{

    @FXML
    private TextField namaSiswaField;

    @FXML
    private TextField kunciJawabanField;

    @FXML
    private Button btnPilihFile;
    
    @FXML
    private Label namaFileLabel;

    @FXML
    private Button btnHitung;

    @FXML
    private Button btnReset;

    @FXML 
    private Label hasilNilaiLabel;

    @FXML
    private TextArea hasilScanArea;

    private File selectedFile;

    @FXML
    private void handlePilihFile(){
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Gambar Lembar Jawaban");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("File Gambar", "*.png", "*.jpg", "*.jpeg")
        );
        File file = fileChooser.showOpenDialog(btnPilihFile.getScene().getWindow());
        if (file != null){
            selectedFile = file;
            namaFileLabel.setText(file.getName());
        }
    }

    @FXML
    private void handleHitungNilai(){
        if (selectedFile == null) {
            hasilNilaiLabel.setText("Status: Pilih gambar dulu!");
            hasilScanArea.setText("Silahkan klik 'Pilih Gambar...' sebelum melakukan scan.");
            return;
        }

        btnHitung.setDisable(true);
        hasilNilaiLabel.setText("Status: Mengirim ke AI Service...");
        hasilScanArea.clear();
        
        new Thread(() -> {
            try {
                String boundary  ="----JavaFXBoundary" + System.currentTimeMillis();
                byte[] body = buildMultipartBody(boundary, selectedFile);

                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://127.0.0.1:8000/scan"))
                    .header("Content-Type", "multipart/form-data; boundary="+ boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                    .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                Platform.runLater(() -> {
                    btnHitung.setDisable(false);
                    if (response.statusCode() ==200){
                        hasilNilaiLabel.setText("Status: Scan Berhasil! ("+ namaSiswaField.getText()+")");
                        hasilScanArea.setText(response.body());
                    } else{
                        hasilNilaiLabel.setText("Status: Gagal (HTTP"+ response.statusCode()+")");
                        hasilScanArea.setText(response.body());
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    btnHitung.setDisable(false);
                    hasilNilaiLabel.setText("Status: Gagal terhubung ke AI Service");
                    hasilScanArea.setText("Pastikan server Python(uvicorn main:app --reload) sudah berjalan.\nError:"+e.getMessage());
                });
            }
        }).start();
    }
    private  byte[] buildMultipartBody(String boundary, File file) throws Exception{
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        String lineBreak = "\r\n";

        out.write(("--"+boundary+lineBreak).getBytes(StandardCharsets.UTF_8));
        out.write(("Content-Disposition: form-data; name=\"file\"; filename=\""+file.getName() +"\""+lineBreak).getBytes(StandardCharsets.UTF_8));
        String contentType=file.getName().toLowerCase().endsWith(".png")? "image/png" : "image/jpeg";
        out.write(("Content-Type:" + contentType + lineBreak + lineBreak).getBytes(StandardCharsets.UTF_8));
        out.write(Files.readAllBytes(file.toPath()));
        out.write((lineBreak + "--" + boundary + "--" + lineBreak).getBytes(StandardCharsets.UTF_8));

        return out.toByteArray();
    }

    @FXML
    private void handleReset(){
        selectedFile=null;
        namaSiswaField.clear();
        kunciJawabanField.clear();
        namaFileLabel.setText("Belum ada file dipilih");
        hasilNilaiLabel.setText("Status: Menunggu scan...");
        hasilScanArea.clear();
    }
}
