package com.example.tripplanningapp;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.PreferenceManager;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.gson.Gson;
import java.text.SimpleDateFormat;
import java.util.*;

public class EditActivity extends AppCompatActivity {

    TextView dateText;
    Button pickDateBtn,saveBtn;
    EditText titleInput,cityInput,notesInput;
    RadioGroup categoryGroup;
    Switch prioritySwitch;
    CheckBox bookedCheck;
    long selectedDate=0L;
    SimpleDateFormat df=new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault());
    Gson gson=new Gson();
    SharedPreferences pref;
    SharedPreferences.Editor ed;
    itemsPlans item;
    int pos=-1;
    boolean clearedEdit=false;

    @Override
    protected void onCreate(Bundle b){
        super.onCreate(b);
        setContentView(R.layout.edit_item);

        dateText=findViewById(R.id.dateText);
        pickDateBtn=findViewById(R.id.pickDateBtn);
        saveBtn=findViewById(R.id.saveBtn);
        titleInput=findViewById(R.id.titleInput);
        cityInput=findViewById(R.id.cityInput);
        notesInput=findViewById(R.id.notesInput);
        categoryGroup=findViewById(R.id.categoryGroup);
        prioritySwitch=findViewById(R.id.prioritySwitch);
        bookedCheck=findViewById(R.id.bookedCheck);

        pref= PreferenceManager.getDefaultSharedPreferences(this);
        ed=pref.edit();

        String json=getIntent().getStringExtra("item_json");
        pos=getIntent().getIntExtra("pos",-1);
        if(json!=null){
            item=gson.fromJson(json,itemsPlans.class);
        }

        loadTempOrItem();

        pickDateBtn.setOnClickListener(v->showDate());
        saveBtn.setOnClickListener(v->saveEdit());
    }

    void loadTempOrItem(){
        long baseDate=item!=null?item.getDate():MaterialDatePicker.todayInUtcMilliseconds();
        selectedDate=pref.getLong("edit_date",baseDate);
        dateText.setText(df.format(new Date(selectedDate)));

        String baseTitle=item!=null?item.getTitle():"";
        String baseCity=item!=null?item.getCity():"";
        String baseNotes=item!=null?item.getNotes():"";
        boolean basePr=item!=null && item.isPriorityHigh();
        boolean baseBk=item!=null && item.isBooked();
        String baseCat=item!=null?item.getCategory():"";

        titleInput.setText(pref.getString("edit_title",baseTitle));
        cityInput.setText(pref.getString("edit_city",baseCity));
        notesInput.setText(pref.getString("edit_notes",baseNotes));
        prioritySwitch.setChecked(pref.getBoolean("edit_pr",basePr));
        bookedCheck.setChecked(pref.getBoolean("edit_bk",baseBk));

        String cat=pref.getString("edit_cat",baseCat);
        if(cat!=null){
            switch(cat){
                case "Adventure": categoryGroup.check(R.id.adventureRadio);break;
                case "Relax": categoryGroup.check(R.id.relaxRadio);break;
                case "Work": categoryGroup.check(R.id.workRadio);break;
                case "Culture": categoryGroup.check(R.id.cultureRadio);break;
            }
        }
    }

    @Override
    protected void onPause(){
        super.onPause();
        if(clearedEdit) return;
        ed.putLong("edit_date",selectedDate);
        ed.putString("edit_title",titleInput.getText().toString());
        ed.putString("edit_city",cityInput.getText().toString());

        ed.putString("edit_notes",notesInput.getText().toString());
        ed.putBoolean("edit_pr",prioritySwitch.isChecked());
        ed.putBoolean("edit_bk",bookedCheck.isChecked());

        int idR=categoryGroup.getCheckedRadioButtonId();
        if(idR!=-1){
            RadioButton rb=findViewById(idR);
            ed.putString("edit_cat",rb.getText().toString());
        }
        ed.commit();
    }

    void showDate(){
        MaterialDatePicker<Long> p=MaterialDatePicker.Builder.datePicker().setTitleText("Pick trip date")
                .setSelection(selectedDate).build();
        p.show(getSupportFragmentManager(),"edit_date");
        p.addOnPositiveButtonClickListener(s->{
            selectedDate=s;
            dateText.setText(df.format(new Date(selectedDate)));
        });
    }

    void saveEdit(){
        String t=titleInput.getText().toString().trim();
        String c=cityInput.getText().toString().trim();
        if(t.isEmpty()||c.isEmpty()){
            Toast.makeText(this,"Fill title and city",Toast.LENGTH_SHORT).show();
            return;
        }
        int idR=categoryGroup.getCheckedRadioButtonId();
        String cat="";
        if(idR!=-1){
            RadioButton rb=findViewById(idR);
            cat=rb.getText().toString();
        }
        String realId=item!=null?item.getId():""+System.currentTimeMillis();
        itemsPlans newItem=new itemsPlans(
                realId,
                t,c,selectedDate,cat,
                prioritySwitch.isChecked(),
                bookedCheck.isChecked(),
                notesInput.getText().toString()
        );

        clearedEdit=true;
        ed.remove("edit_date");
        ed.remove("edit_title");
        ed.remove("edit_city");
        ed.remove("edit_notes");
        ed.remove("edit_pr");
        ed.remove("edit_bk");
        ed.remove("edit_cat");
        ed.commit();

        Intent i=new Intent();
        i.putExtra("item_json",gson.toJson(newItem));
        i.putExtra("pos",pos);
        setResult(RESULT_OK,i);
        finish();
    }
}
