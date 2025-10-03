package com.example.omes;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

public class BuyAdapter extends BaseAdapter {
    private final String buydialogname[];
    private final int buydialogicons[];
    Context context;

    public BuyAdapter(String[] buydialogname, int[] buydialogicons,Context context) {
        this.buydialogname = buydialogname;
        this.buydialogicons = buydialogicons;
        this.context=context;
    }

    @Override
    public int getCount() {
        return buydialogname.length;
    }

    @Override
    public Object getItem(int i) {
        return buydialogname.length;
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

        img.setImageResource((buydialogicons[i]));
        tv.setText(buydialogname[i]);

        return view;

    }
}
