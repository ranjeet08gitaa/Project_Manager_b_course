package com.example.pojectmanager.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.TextUtils
import android.view.WindowManager
import android.widget.Toast
import com.example.pojectmanager.R
import com.example.pojectmanager.firebase.FireStoreClass
import com.example.pojectmanager.models.User

//import com.google.firebase.auth.ktx.auth
//import com.google.firebase.ktx.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.android.synthetic.main.activity_sign_up.*

@Suppress("DEPRECATION")
class SignUpActivity : BaseActivity() {

//    private lateinit var auth: FirebaseAuth
    override fun onCreate(savedInstanceState: Bundle?) {
        //This call the parent constructor
        super.onCreate(savedInstanceState)
//        auth = Firebase.auth
        setContentView(R.layout.activity_sign_up)

        // This is used to hide the status bar and make the splash screen as a full screen activity.
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        setupActionBar()
    }



    private fun setupActionBar() {

        setSupportActionBar(toolbar_sign_up_activity)

        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setHomeAsUpIndicator(R.drawable.ic_black_color_back_24dp)
        }

        toolbar_sign_up_activity.setNavigationOnClickListener { onBackPressed() }
        btn_sign_up.setOnClickListener{
            registerUser()
        }
    }
    private fun registerUser(){
        val name:String =et_name.text.toString().trim(){ it <= ' '}
        val email:String =et_email.text.toString().trim(){ it <= ' '}
        val password:String =et_password.text.toString().trim(){ it <= ' '}

        if(validateForm(name, email, password)){
           showProgressDialog(resources.getString(R.string.please_wait))

           FirebaseAuth.getInstance()
               .createUserWithEmailAndPassword(email,password).addOnCompleteListener { task ->
                   if (task.isSuccessful) {
                       val firebaseUser: FirebaseUser = task.result!!.user!!
                       val registeredEmail = firebaseUser.email!!
                       val user = User(firebaseUser.uid,name,registeredEmail)
                       FireStoreClass().registeredUser(this,user)
                        startActivity(Intent(this,MainActivity::class.java))

                   } else {
                       Toast.makeText(this, task.exception!!.message, Toast.LENGTH_LONG).show()
                   }
               }

        }

    }
    private fun validateForm(name:String,email:String,password:String) :Boolean{
        return when {
            TextUtils.isEmpty(name) ->{
                showErrorSnackBar("please enter a name")
                false
            }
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
    fun userRegisteredSuccess(){
        Toast.makeText(this,"you have successfully registered ",Toast.LENGTH_LONG).show()
        hideProgressDialog()
        FirebaseAuth.getInstance().signOut()
        finish()

    }

}