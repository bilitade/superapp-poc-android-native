// MiniAppAdapter.java
package com.coopbank.androidtencentnfi;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.tencent.tmf.mini.api.TmfMiniSDK;
import com.tencent.tmf.mini.api.bean.MiniStartOptions;
import java.util.List;

public class MiniAppAdapter extends RecyclerView.Adapter<MiniAppAdapter.MiniAppViewHolder> {

    private List<MiniAppModel> miniApps;
    private Context context;

    public MiniAppAdapter(Context context, List<MiniAppModel> miniApps) {
        this.context = context;
        this.miniApps = miniApps;
    }

    @Override
    public MiniAppViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_mini_app, parent, false);
        return new MiniAppViewHolder(view);
    }

    @Override
    public void onBindViewHolder(MiniAppViewHolder holder, int position) {
        MiniAppModel app = miniApps.get(position);
        holder.name.setText(app.name);
        Glide.with(context).load(app.iconUrl).into(holder.icon);
        holder.itemView.setOnClickListener(v -> {
            TmfMiniSDK.startMiniApp((Activity) context, app.appId, new MiniStartOptions());
        });
    }

    @Override
    public int getItemCount() {
        return miniApps.size();
    }

    public static class MiniAppViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView name;

        public MiniAppViewHolder(View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.miniAppIcon);
            name = itemView.findViewById(R.id.miniAppName);
        }
    }
}
