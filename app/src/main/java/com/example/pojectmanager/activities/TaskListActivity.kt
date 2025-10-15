package com.example.pojectmanager.activities
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import androidx.recyclerview.widget.LinearLayoutManager

import com.example.pojectmanager.R
import com.example.pojectmanager.adapters.TaskListItemsAdapter
import com.example.pojectmanager.firebase.FireStoreClass
import com.example.pojectmanager.models.Board
import com.example.pojectmanager.models.Card
import com.example.pojectmanager.models.Task
import com.example.pojectmanager.models.User
import com.example.pojectmanager.utils.Constants
import kotlinx.android.synthetic.main.activity_task_list.*


class TaskListActivity : BaseActivity() {
    private lateinit var mBoardDetails: Board
    private lateinit var mDocumentId:String
   lateinit var mAssignedMembersDetailList:ArrayList<User>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_list)


        if (intent.hasExtra(Constants.DOCUMENT_ID)){
            mDocumentId= intent.getStringExtra(Constants.DOCUMENT_ID).toString()
        }
        showProgressDialog(resources.getString(R.string.please_wait))
        FireStoreClass().getBoardDetails(this,mDocumentId)

    }
    private fun setupActionBar() {

        setSupportActionBar(toolbar_task_list_activity)

        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setHomeAsUpIndicator(R.drawable.ic_white_color_back_24dp)
            actionBar.title = mBoardDetails.name
        }

        toolbar_task_list_activity.setNavigationOnClickListener { onBackPressed() }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode == Activity.RESULT_OK && requestCode == MEMBER_REQUEST_CODE || requestCode == CARD_ITEM_CHANGE_REQUEST_CODE){
            showProgressDialog(resources.getString(R.string.please_wait))
            FireStoreClass().getBoardDetails(this,mDocumentId)
        }else{
            Log.e("Cancelled","cancelled")
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_members,menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
       when(item.itemId){
           R.id.action_members-> {
        val intent = Intent(this,MembersActivity::class.java)
              intent.putExtra(Constants.BOARD_DETAIL,mBoardDetails)
               startActivityForResult(intent, MEMBER_REQUEST_CODE)
               return true
           }
       }
        return super.onOptionsItemSelected(item)
    }

    fun boardDetails(board: Board){
        mBoardDetails = board
        hideProgressDialog()
        setupActionBar()



        showProgressDialog(resources.getString(R.string.please_wait))
        FireStoreClass().getAssignedMembersListDetails(this,mBoardDetails.assignedTo)
    }
    fun updateTaskList(position:Int,listName: String,model:Task){
        val task = Task(listName,model.createdBy)
        mBoardDetails.taskList[position] = task
        mBoardDetails.taskList.removeAt(mBoardDetails.taskList.size-1)
        // Show the progress dialog.
        showProgressDialog(resources.getString(R.string.please_wait))
        FireStoreClass().addUpdateTaskList(this@TaskListActivity, mBoardDetails)

    }
    fun createTaskList(taskListName: String) {
        val task = Task(taskListName, FireStoreClass().getCurrentUserId())

        mBoardDetails.taskList.add(0,task)
        // sir ek ziro ke karan poora khel badal gya tha btaw


        mBoardDetails.taskList.removeAt(mBoardDetails.taskList.size - 1)
        // Show the progress dialog.
        showProgressDialog(resources.getString(R.string.please_wait))
        FireStoreClass().addUpdateTaskList(this@TaskListActivity, mBoardDetails)
    }
    fun deleteTaskList(position: Int){
        mBoardDetails.taskList.removeAt(position)
        mBoardDetails.taskList.removeAt(mBoardDetails.taskList.size - 1)
        // Show the progress dialog.
        showProgressDialog(resources.getString(R.string.please_wait))
        FireStoreClass().addUpdateTaskList(this@TaskListActivity, mBoardDetails)
    }
    fun addCardToTaskList(position: Int,cardName:String){
        mBoardDetails.taskList.removeAt(mBoardDetails.taskList.size - 1)

        val cardAssignedUsersList: ArrayList<String> = ArrayList()
        cardAssignedUsersList.add(FireStoreClass().getCurrentUserId())
        val card = Card(cardName,FireStoreClass().getCurrentUserId(),cardAssignedUsersList)
        val cardList =mBoardDetails.taskList[position].cards
        cardList.add(card)

        val task= Task(mBoardDetails.taskList[position].title,
        mBoardDetails.taskList[position].createdBy,
        cardList)
        mBoardDetails.taskList[position] = task

        showProgressDialog(resources.getString(R.string.please_wait))
        FireStoreClass().addUpdateTaskList(this@TaskListActivity, mBoardDetails)

    }
    fun cardDetails(taskListPosition:Int, cardPosition: Int){
        val intent =Intent(this,CardDetailsActivity::class.java)
        intent.putExtra(Constants.BOARD_DETAIL,mBoardDetails)
        intent.putExtra(Constants.TASK_LIST_ITEM_POSITION,taskListPosition)
        intent.putExtra(Constants.CARD_LIST_ITEM_POSITION,cardPosition)
        intent.putExtra(Constants.BOARD_MEMBERS_LIST,mAssignedMembersDetailList)
        startActivityForResult(intent, CARD_ITEM_CHANGE_REQUEST_CODE)
    }
    fun boardMemberDetailList(list:ArrayList<User>){
        mAssignedMembersDetailList =list
        hideProgressDialog()
        val addTaskList = Task(resources.getString(R.string.add_list))
        mBoardDetails.taskList.add(addTaskList)
//        board.taskList.add(addTaskList)

        rv_task_list.layoutManager =LinearLayoutManager(this,LinearLayoutManager.HORIZONTAL,false)
        rv_task_list.setHasFixedSize(true)

        val adapter = TaskListItemsAdapter(this,mBoardDetails.taskList)/// yaha pe galt tha
        rv_task_list.adapter = adapter
    }
    fun updateCardsInTaskList(taskListPosition: Int,cards:ArrayList<Card>){
        mBoardDetails.taskList.removeAt(mBoardDetails.taskList.size -1)
       mBoardDetails.taskList[taskListPosition].cards = cards
       showProgressDialog(resources.getString(R.string.please_wait))
       FireStoreClass().addUpdateTaskList(this,mBoardDetails)
    }

     fun addUpdateTaskListSuccess(){
        hideProgressDialog()
        showProgressDialog(resources.getString(R.string.please_wait))
        FireStoreClass().getBoardDetails(this@TaskListActivity,mBoardDetails.documentId)
    }
    companion object{
        private const val MEMBER_REQUEST_CODE:Int =13
        private const val CARD_ITEM_CHANGE_REQUEST_CODE:Int =14
    }
}