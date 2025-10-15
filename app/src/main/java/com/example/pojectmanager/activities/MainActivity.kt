package com.example.pojectmanager.activities

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.GravityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.pojectmanager.R
import com.example.pojectmanager.adapters.BoardItemAdapter
import com.example.pojectmanager.firebase.FireStoreClass
import com.example.pojectmanager.models.Board
import com.example.pojectmanager.models.User
import com.example.pojectmanager.utils.Constants
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.iid.FirebaseInstanceIdReceiver
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.android.synthetic.main.app_bar_main.*
import kotlinx.android.synthetic.main.content_main.*
import kotlinx.android.synthetic.main.nav_header_main.*
//import com.google.firebase.iid.FirebaseInstanceId

@Suppress("DEPRECATION")
class MainActivity :BaseActivity(),NavigationView.OnNavigationItemSelectedListener{

   private lateinit var mUserName:String
   private lateinit var mSharedPreferences: SharedPreferences

companion object {
    const val MY_PROFILE_REQUEST_CODE :Int = 11
    const val CREATE_BOARD_REQUEST_CODE:Int= 12
}
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        setUpActionBar()
        nav_view.setNavigationItemSelectedListener (this)

//        mSharedPreferences = this.getSharedPreferences(
//            Constants.PROGEMANAG_PREFERENCES,Context.MODE_PRIVATE
//        )
//        val tokenUpdated = this.mSharedPreferences
//            .getBoolean(Constants.FCM_TOKEN_UPDATED,false)
//        // Here if the token is already updated than we don't need to update it every time.
//        if (tokenUpdated) {
//            // Get the current logged in user details.
//            // Show the progress dialog.
//            showProgressDialog(resources.getString(R.string.please_wait))
//            FireStoreClass().loadUserData(this@MainActivity, true)
//        } else {
//            FirebaseInstanceId.getInstance()
//                .instanceId.addOnSuccessListener(this@MainActivity) { instanceIdResult ->
//                    updateFCMToken(instanceIdResult.token)
//                }
//        }

        FireStoreClass().loadUserData(this@MainActivity,true)
        fab_create_board.setOnClickListener{
            val intent = Intent(this,CreateBoard::class.java)
            intent.putExtra(Constants.NAME,mUserName)
            startActivityForResult(intent, CREATE_BOARD_REQUEST_CODE)
        }

    }
    private fun setUpActionBar(){
        setSupportActionBar(toolbar_main_activity)
        toolbar_main_activity.setNavigationIcon(R.drawable.ic_action_navigation_menu)
        toolbar_main_activity.setNavigationOnClickListener {
           toggleDrawer()
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if(resultCode == Activity.RESULT_OK && requestCode == MY_PROFILE_REQUEST_CODE){
            FireStoreClass().loadUserData(this)
        }else if (resultCode == Activity.RESULT_OK && requestCode == CREATE_BOARD_REQUEST_CODE){
            FireStoreClass().getBoardsList(this)
        }
        else{
            Log.e("cancelled","cancelled")
        }
    }
    fun updateNavigationUserDetails(user: User, isToReadBoardsList: Boolean) {

        hideProgressDialog()

        mUserName = user.name

        // The instance of the header view of the navigation view.
        val headerView = nav_view.getHeaderView(0)

        // The instance of the user image of the navigation view.
        val navUserImage = headerView.findViewById<ImageView>(R.id.iv_user_image)

        // Load the user image in the ImageView.
        Glide
            .with(this@MainActivity)
            .load(user.image) // URL of the image
            .centerCrop() // Scale type of the image.
            .placeholder(R.drawable.ic_user_place_holder) // A default place holder
            .into(navUserImage) // the view in which the image will be loaded.

        // The instance of the user name TextView of the navigation view.
        val navUsername = headerView.findViewById<TextView>(R.id.tv_username)
        // Set the user name
        navUsername.text = user.name

        // TODO (Step 8: Here if the isToReadBoardList is TRUE then get the list of boards.)
        // START
        if (isToReadBoardsList) {
            // Show the progress dialog.
            showProgressDialog(resources.getString(R.string.please_wait))
            FireStoreClass().getBoardsList(this@MainActivity)
        }
        // END
    }

    fun populateBoardsListToUI(boardsList: ArrayList<Board>) {

        hideProgressDialog()

        if (boardsList.size > 0) {

            rv_boards_list.visibility = View.VISIBLE
            tv_no_boards_available.visibility = View.GONE

            rv_boards_list.layoutManager = LinearLayoutManager(this@MainActivity)
            rv_boards_list.setHasFixedSize(true)

            // Create an instance of TaskListItemsAdapter and pass the boardList to it.
            val adapter = BoardItemAdapter(this@MainActivity, boardsList)
            rv_boards_list.adapter = adapter // Attach the adapter to the recyclerView.

            adapter.setOnClickListener(object :BoardItemAdapter.OnClickListener{
                @SuppressLint("SuspiciousIndentation")
                override fun onClick(position: Int, model: Board) {

                  val intent =  Intent(this@MainActivity,TaskListActivity::class.java)
                    intent.putExtra(Constants.DOCUMENT_ID,model.documentId)
                    startActivity( intent)
                }
            }


            )


        } else {
            rv_boards_list.visibility = View.GONE
            tv_no_boards_available.visibility = View.VISIBLE
        }
    }
    // END

    private  fun toggleDrawer(){
        if(drawer_layout.isDrawerOpen(GravityCompat.START)){
            drawer_layout.closeDrawer(GravityCompat.START)

        }else{
            drawer_layout.openDrawer(GravityCompat.START)
        }
    }

    @SuppressLint("MissingSuperCall")
    override fun onBackPressed() {
        if(drawer_layout.isDrawerOpen(GravityCompat.START)){
            drawer_layout.closeDrawer(GravityCompat.START)

        }else{
            doubleBackToExit()
        }
    }

     override fun onNavigationItemSelected(item: MenuItem): Boolean {
       when(item.itemId){
           R.id.nav_my_profile -> {
               startActivityForResult(Intent(this,MyProfileActivity::class.java),
                   MY_PROFILE_REQUEST_CODE)
           }
           R.id.nav_sign_out -> {
               FirebaseAuth.getInstance().signOut()
               mSharedPreferences.edit().clear().apply()
               val intent = Intent(this,IntroActivity::class.java)
               intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
               startActivity(intent)
               finish()


           }
       }
        drawer_layout.closeDrawer(GravityCompat.START)
        return true
    }
    fun tokenUpdateSuccess(){
        hideProgressDialog()
        val editor:SharedPreferences.Editor =mSharedPreferences.edit()
        editor.putBoolean(Constants.FCM_TOKEN_UPDATED,true)
        editor.apply()
        showProgressDialog(resources.getString(R.string.please_wait))
        FireStoreClass().loadUserData(this,true)
    }
    private fun updateFCMToken(token:String){
    val userHashMap =HashMap<String,Any>()
        userHashMap[Constants.FCM_TOKEN] =token
        showProgressDialog(resources.getString(R.string.please_wait))
        FireStoreClass().updateUserProfileData(this,userHashMap)
    }
}
