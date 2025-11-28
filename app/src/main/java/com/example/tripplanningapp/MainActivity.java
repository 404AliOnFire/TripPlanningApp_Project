package com.example.tripplanningapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    EditText searchField;
    RecyclerView tripList;
    Button addButton,loadButton,saveButton,searchButton;
    CheckBox filterBooked,filterPriority;
    List<itemsPlans> items=new ArrayList<>();
    List<itemsPlans> filtered=new ArrayList<>();
    public static final String DATA="DATA";
    SharedPreferences pref;
    SharedPreferences.Editor editor;
    Gson gson=new Gson();
    AdapterTrip adapter;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),(v,insets)->{
            Insets s=insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(s.left,s.top,s.right,s.bottom);
            return insets;
        });

        searchField=findViewById(R.id.fieldSearch);
        tripList=findViewById(R.id.recycler);
        addButton=findViewById(R.id.addClick);
        saveButton=findViewById(R.id.saveButton);
        loadButton=findViewById(R.id.loadButton);
        searchButton=findViewById(R.id.searchButton);
        filterBooked=findViewById(R.id.filterBooked);
        filterPriority=findViewById(R.id.filterPriority);

        pref= PreferenceManager.getDefaultSharedPreferences(this);
        editor=pref.edit();

        adapter=new AdapterTrip((ArrayList<itemsPlans>)filtered);
        tripList.setLayoutManager(new LinearLayoutManager(this));
        tripList.setAdapter(adapter);

        loadData();
        applyFilter();

        addButton.setOnClickListener(v->{
            Intent i=new Intent(MainActivity.this,AddActivity.class);
            startActivityForResult(i,100);
        });

        saveButton.setOnClickListener(v->{
            String json=gson.toJson(items);
            editor.putString(DATA,json);
            editor.commit();
            Toast.makeText(MainActivity.this,"Saved!",Toast.LENGTH_SHORT).show();
        });

        loadButton.setOnClickListener(v->{
            loadData();
            applyFilter();
        });

        searchButton.setOnClickListener(v->{
            applyFilter();
        });

        filterBooked.setOnCheckedChangeListener((buttonView,isChecked)-> applyFilter());
        filterPriority.setOnCheckedChangeListener((buttonView,isChecked)-> applyFilter());

        adapter.setOnItemClickListener((item,pos)->{
            int index=findIndexById(item.getId());
            if(index==-1) return;
            Intent i=new Intent(MainActivity.this,EditActivity.class);
            i.putExtra("item_json",gson.toJson(item));
            i.putExtra("pos",index);
            startActivityForResult(i,200);
        });

        adapter.setOnItemLongClickListener((item,pos)->{
            int index=findIndexById(item.getId());
            if(index==-1) return;
            items.remove(index);
            applyFilter();
            Toast.makeText(MainActivity.this,"Deleted "+item.getTitle(),Toast.LENGTH_SHORT).show();
        });
    }

    int findIndexById(String id){
        if(id==null) return -1;
        for(int i=0;i<items.size();i++){
            if(id.equals(items.get(i).getId())) return i;
        }
        return -1;
    }

    @SuppressLint("NotifyDataSetChanged")
    void loadData(){
        String str=pref.getString(DATA,"");
        if(!str.isEmpty()){
            itemsPlans[] arr=gson.fromJson(str,itemsPlans[].class);
            items.clear();
            Collections.addAll(items,arr);
            Toast.makeText(MainActivity.this,"Loaded: "+items.size(),Toast.LENGTH_SHORT).show();
        }else{
            items.clear();
            Toast.makeText(MainActivity.this,"No Data Found",Toast.LENGTH_SHORT).show();
        }
    }

    void applyFilter(){
        String q=searchField.getText().toString().trim().toLowerCase();
        boolean fb=filterBooked.isChecked();
        boolean fp=filterPriority.isChecked();

        filtered.clear();
        for(itemsPlans it:items){
            if(fb && !it.isBooked()) continue;
            if(fp && !it.isPriorityHigh()) continue;

            if(!q.isEmpty()){
                String t=it.getTitle()==null?"":it.getTitle().toLowerCase();
                String c=it.getCity()==null?"":it.getCity().toLowerCase();
                String cat=it.getCategory()==null?"":it.getCategory().toLowerCase();
                if(!(t.contains(q)||c.contains(q)||cat.contains(q))) continue;
            }
            filtered.add(it);
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onPause(){
        super.onPause();
        String json=gson.toJson(items);
        editor.putString(DATA,json);
        editor.commit();
    }

    @Override
    protected void onActivityResult(int rc,int res,Intent data){
        super.onActivityResult(rc,res,data);
        if(res!=RESULT_OK || data==null) return;

        if(rc==100){
            String json=data.getStringExtra("item_json");
            if(json!=null){
                itemsPlans item=gson.fromJson(json,itemsPlans.class);
                items.add(item);
                applyFilter();
            }
        }else if(rc==200){
            String json=data.getStringExtra("item_json");
            int pos=data.getIntExtra("pos",-1);
            if(json!=null && pos!=-1){
                itemsPlans item=gson.fromJson(json,itemsPlans.class);
                items.set(pos,item);
                applyFilter();
            }
        }
    }
}
