package com.example.bigdecimalarithmetic;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;


public class CommunicateActivity extends AppCompatActivity {
    private Socket socket = null;
    private PrintWriter out = null;
    private Scanner in = null;
    private TextView tv;

    // In onCreate, connect to the server, and then wait for the
    // user to input the numbers + operation and press the button

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_communicate);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int port;
        String hostname;

        // Get the hostname from the intent

        Intent intent = getIntent();
        hostname = intent.getStringExtra(MainActivity.HOST_NAME);

        // Get the port from the intent.  Default port is 4000

        port = intent.getIntExtra(MainActivity.PORT, 4000);

        // get a handle on the TextView for displaying the status

        tv = (TextView) findViewById(R.id.text_answer);

        // Try to open the connection to the server

        try {
            socket = new Socket(hostname, port);

            out = new PrintWriter(socket.getOutputStream(), true);
            in = new Scanner(new InputStreamReader(socket.getInputStream()));

            tv.setText("Connected to server.");
        } catch (IOException e)  // socket problems
        {
            tv.setText("Problem: " + e.toString());
            socket = null;
        }

    } // end onCreate

    public void sendOperation(View view) {
        EditText et1 = findViewById(R.id.edit_operation);
        EditText et2 = findViewById(R.id.edit_num1);
        EditText et3 = findViewById(R.id.edit_num2);
        String operation;
        String num1;
        String num2;
        String result;


        // are we connected?

        if (socket == null) {
            tv.setText("Not connected.");
        } else {
            // get the question to send to the server (place it in "user_question")

            operation = et1.getText().toString();
            num1 = et2.getText().toString();
            num2 = et3.getText().toString();

            // send  to server

            out.println(operation);
            out.println(num1);
            out.println(num2);

            // read response (into result) and display it

            result = in.nextLine();

            // close connection
            try {
                out.close();
                in.close();
                socket.close();
                socket = null;
            } catch (IOException e) {
                tv.setText("Problem: " + e.toString());
            }

            // display result
            tv.setText("Result: " + result);

        } // end sendQuestion

    } //end communicate activity
}