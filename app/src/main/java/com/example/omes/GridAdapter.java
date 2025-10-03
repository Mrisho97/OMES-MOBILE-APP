package com.example.omes;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

public class GridAdapter extends BaseAdapter {
    private final String name[];
    private final int icons[];
    Context context;

    public GridAdapter(String[] name, int[] icons, Context context) {
        this.name = name;
        this.icons = icons;
        this.context = context;
    }

    @Override
    public int getCount() {
        return name.length;
    }

    @Override
    public Object getItem(int i) {
        return name.length;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        LayoutInflater layoutInflater=(LayoutInflater) context.getSystemService(context.LAYOUT_INFLATER_SERVICE);
        view=layoutInflater.inflate(R.layout.singleframe,null);

        ImageView img=(ImageView)view.findViewById(R.id.imageicon);
        TextView tv=(TextView)view.findViewById(R.id.textdata);

        img.setImageResource((icons[i]));
        tv.setText(name[i]);

        return view;

    }
}
