package com.example.pojectmanager.activities

import android.content.Intent

import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import com.example.pojectmanager.R
import com.example.pojectmanager.models.User
import com.google.firebase.auth.FirebaseAuth
import kotlinx.android.synthetic.main.activity_sign_in.*


class SignInActivity : BaseActivity() {

    private lateinit var auth: FirebaseAuth





    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in)

        auth = FirebaseAuth.getInstance()


        // This is used to hide the status bar and make the splash screen as a full screen activity.
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        btn_sign_in.setOnClickListener{
            registerSignInUser()
        }
        setupActionBar()
    }

    fun signInSuccess(user: User?){
        hideProgressDialog()
        startActivity(Intent(this,MainActivity::class.java))
        finish()
    }

    private fun setupActionBar() {

        setSupportActionBar(toolbar_sign_in_activity)

        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setHomeAsUpIndicator(R.drawable.ic_black_color_back_24dp)
        }

        toolbar_sign_in_activity.setNavigationOnClickListener { onBackPressed() }
    }
    private fun registerSignInUser(){
        val email:String =et_email_signin.text.toString().trim(){ it <= ' '}
        val password:String =et_password_signin.text.toString().trim(){ it <= ' '}

        if(validateForm(email,password)){
            showProgressDialog(resources.getString(R.string.please_wait))
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        hideProgressDialog()
                        // Sign in success, update UI with the signed-in user's information
                        Log.d("Sign in", "signInWithEmail:success")
                        val user = auth.currentUser
                        Toast.makeText(
                            baseContext,
                            "Authentication Success",
                            Toast.LENGTH_SHORT,
                        ).show()
                        startActivity(Intent(this,MainActivity::class.java))
//                        updateUI(user)
                    } else {

                        Log.w("Sing in", "signInWithEmail:failure", task.exception)
                        Toast.makeText(
                            baseContext,
                            "Authentication failed.",
                            Toast.LENGTH_SHORT,
                        ).show()
//                        updateUI(null)
                    }
                }
        }

    }
    private fun validateForm(email:String,password:String) :Boolean{
        return when {

            TextUtils.isEmpty(email) ->{
                showErrorSnackBar("please enter your email address")
                false
            }
            TextUtils.isEmpty(password) ->{
                showErrorSnackBar("please enter a password ")
                false
            } else -> {
                true
            }
        }
    }
}
// END