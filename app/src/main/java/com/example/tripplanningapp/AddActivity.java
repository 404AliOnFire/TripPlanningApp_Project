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

public class AddActivity extends AppCompatActivity {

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
    boolean clearedTemp=false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.add_item);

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

        loadTemp();

        pickDateBtn.setOnClickListener(v->showDate());
        saveBtn.setOnClickListener(v->saveTrip());
    }

    void loadTemp(){
        selectedDate=pref.getLong("temp_date",MaterialDatePicker.todayInUtcMilliseconds());
        dateText.setText(df.format(new Date(selectedDate)));
        titleInput.setText(pref.getString("temp_title",""));
        cityInput.setText(pref.getString("temp_city",""));

        notesInput.setText(pref.getString("temp_notes",""));
        prioritySwitch.setChecked(pref.getBoolean("temp_pr",false));

        bookedCheck.setChecked(pref.getBoolean("temp_bk",false));
        String cat=pref.getString("temp_cat","");

        switch(cat){
            case "Adventure": categoryGroup.check(R.id.adventureRadio);break;
            case "Relax": categoryGroup.check(R.id.relaxRadio);break;
            case "Work": categoryGroup.check(R.id.workRadio);break;
            case "Culture": categoryGroup.check(R.id.cultureRadio);break;
        }
    }

    @Override
    protected void onPause(){
        super.onPause();
        if(clearedTemp) return;
        ed.putLong("temp_date",selectedDate);
        ed.putString("temp_title",titleInput.getText().toString());
        ed.putString("temp_city",cityInput.getText().toString());
        ed.putString("temp_notes",notesInput.getText().toString());
        ed.putBoolean("temp_pr",prioritySwitch.isChecked());
        ed.putBoolean("temp_bk",bookedCheck.isChecked());
        int idR=categoryGroup.getCheckedRadioButtonId();
        if(idR!=-1){
            RadioButton rb=findViewById(idR);
            ed.putString("temp_cat",rb.getText().toString());
        }
        ed.commit();
    }

    void showDate(){
        MaterialDatePicker<Long> p=MaterialDatePicker.Builder.datePicker().setTitleText("Pick trip date")
                .setSelection(selectedDate).build();
        p.show(getSupportFragmentManager(),"x");
        p.addOnPositiveButtonClickListener(s->{
            selectedDate=s;
            dateText.setText(df.format(new Date(selectedDate)));
        });
    }

    void saveTrip(){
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
        itemsPlans item=new itemsPlans(
                ""+System.currentTimeMillis(),
                t,c,selectedDate,cat,
                prioritySwitch.isChecked(),
                bookedCheck.isChecked(),
                notesInput.getText().toString()
        );

        clearedTemp=true;
        ed.remove("temp_date");

        ed.remove("temp_title");
        ed.remove("temp_city");

        ed.remove("temp_notes");
        ed.remove("temp_pr");

        ed.remove("temp_bk");
        ed.remove("temp_cat");
        ed.commit();

        Intent i=new Intent();
        i.putExtra("item_json",gson.toJson(item));
        setResult(RESULT_OK,i);
        finish();
    }
}
