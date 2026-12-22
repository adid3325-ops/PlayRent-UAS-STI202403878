package com.example.playrent.util;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.*;

import com.example.playrent.BuildConfig;
import com.example.playrent.database.DatabaseHelper;
import com.example.playrent.model.RentalTransaction;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class AiAssistant {

    public static void show(Context context, DatabaseHelper db) {
        EditText input = new EditText(context);
        input.setHint("Contoh: ringkas kondisi rental");

        TextView output = new TextView(context);
        output.setTextIsSelectable(true);

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 24, 48, 0);
        box.addView(input);
        box.addView(output);

        ScrollView scroll = new ScrollView(context);
        scroll.addView(box);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Asisten AI PlayRent")
                .setView(scroll)
                .setPositiveButton("Tanya", null)
                .setNegativeButton("Tutup", null)
                .show();

        Button send = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        send.setOnClickListener(v -> {
            String question = input.getText().toString().trim();
            if (question.isEmpty()) return;

            send.setEnabled(false);
            output.setText("Sedang berpikir...");
            String data = buildData(db);
            Handler main = new Handler(Looper.getMainLooper());

            new Thread(() -> {
                String answer = request(data, question);
                main.post(() -> {
                    output.setText(answer);
                    send.setEnabled(true);
                });
            }).start();
        });
    }

    private static String buildData(DatabaseHelper db) {
        StringBuilder s = new StringBuilder();
        for (String type : new String[]{"PS3", "PS4", "PS5"}) {
            s.append(type).append(": tarif Rp").append(db.getHourlyRate(type))
                    .append("/jam, tersedia ")
                    .append(db.getAvailableUnitCodesByType(type).size()).append(" unit\n");
        }
        s.append("Total pendapatan sepanjang waktu: Rp")
                .append(db.getTotalRevenue()).append("\nSewa aktif:\n");

        long now = System.currentTimeMillis();
        for (RentalTransaction t : db.getActiveRentals()) {
            long minutes = (t.getEndTimeMillis() - now) / 60000;
            s.append("- ").append(t.getUnitCode()).append(": ")
                    .append(minutes <= 0 ? "waktu habis" : "sisa " + minutes + " menit")
                    .append("\n");
        }
        if (db.getActiveRentals().isEmpty()) s.append("Tidak ada sewa aktif saat ini.\n");
        return s.toString();
    }

    private static String request(String data, String question) {
        HttpURLConnection c = null;
        try {
            JSONArray messages = new JSONArray()
                    .put(new JSONObject().put("role", "system").put("content",
                            "Kamu asisten kasir rental PS. Jawab singkat dalam Bahasa Indonesia, "
                                    + "tanpa markdown, hanya berdasarkan data ini:\n" + data))
                    .put(new JSONObject().put("role", "user").put("content", question));

            JSONObject body = new JSONObject()
                    .put("model", "openrouter/free")
                    .put("messages", messages);

            c = (HttpURLConnection) new URL(
                    "https://openrouter.ai/api/v1/chat/completions").openConnection();
            c.setRequestMethod("POST");
            c.setConnectTimeout(20000);
            c.setReadTimeout(60000);
            c.setRequestProperty("Authorization", "Bearer " + BuildConfig.OPENROUTER_KEY);
            c.setRequestProperty("Content-Type", "application/json");
            c.setDoOutput(true);
            try (OutputStream os = c.getOutputStream()) {
                os.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }

            int code = c.getResponseCode();
            if (code != 200) return "Gagal (kode " + code + "). Cek API key atau coba lagi.";

            try (Scanner sc = new Scanner(c.getInputStream(), "UTF-8").useDelimiter("\\A")) {
                JSONObject msg = new JSONObject(sc.next())
                        .getJSONArray("choices").getJSONObject(0)
                        .getJSONObject("message");
                return msg.isNull("content")
                        ? "AI tidak memberi jawaban, coba lagi."
                        : msg.getString("content").trim();
            }
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        } finally {
            if (c != null) c.disconnect();
        }
    }
}