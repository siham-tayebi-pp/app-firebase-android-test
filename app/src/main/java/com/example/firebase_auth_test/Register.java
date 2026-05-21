package com.example.firebase_auth_test;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Firebase;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class Register extends AppCompatActivity {
    EditText email;
    EditText password;
//    Button lo.gin;
    Button register;
    FirebaseAuth myAuth;//attention
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // code ajouter
        FirebaseApp.initializeApp(getApplicationContext());//attention
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        email= findViewById(R.id.emailId);
        password=findViewById(R.id.passwordId);
//        login=findViewById(R.id.btnLogin);
        register=findViewById(R.id.btnRegister);
        myAuth=FirebaseAuth.getInstance();//attention

        register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(getApplicationContext(),Home.class);
                signUp(email.getText().toString(),password.getText().toString());
//                if(!email.getText().toString().equals("") && !password.getText().toString().equals("")){
//                    Toast.makeText(Register.this, "Login success", Toast.LENGTH_SHORT).show();
//
//                    startActivity(intent);
//                }
            }
    });
}
    public void signUp(String email, String password){
     myAuth.createUserWithEmailAndPassword(email,password).addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
         @Override
         public void onComplete(@NonNull Task<AuthResult> task) {
             if(task.isSuccessful()){
                 Intent intent=new Intent(getApplicationContext(), Home.class);
                 Toast.makeText(Register.this, "Reussite de creation de compte", Toast.LENGTH_SHORT).show();

                 startActivity(intent);
             }else {
                 Toast.makeText(Register.this, "Echec de creation de compte", Toast.LENGTH_SHORT).show();
             }

         }
     });
    }
}

