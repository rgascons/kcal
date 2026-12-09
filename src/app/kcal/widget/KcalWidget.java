package app.kcal.widget;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.List;

public class KcalWidget extends AppWidgetProvider {
    static final String ACTION_REFRESH = "app.kcal.widget.REFRESH";

    @Override
    public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
        render(context, mgr, ids);
        scheduleMidnight(context);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_REFRESH.equals(intent.getAction())) {
            refreshAll(context);
        }
    }

    /** Redraws every placed widget. Called after each log change and at midnight. */
    static void refreshAll(Context context) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(context);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(context, KcalWidget.class));
        if (ids != null && ids.length > 0) {
            render(context, mgr, ids);
            scheduleMidnight(context);
        }
    }

    private static void render(Context context, AppWidgetManager mgr, int[] ids) {
        List<Store.Entry> entries = Store.today(context);
        int total = Store.total(entries);
        int limit = Store.limit(context);
        Store.Look look = Store.lookFor(total, limit);

        RemoteViews v = new RemoteViews(context.getPackageName(), R.layout.widget);
        v.setInt(R.id.root, "setBackgroundResource", look.widgetBg);

        v.setTextViewText(R.id.total, Store.fmt(total));
        v.setTextViewText(R.id.limit, " / " + Store.fmt(limit));
        String sub = Store.remainingText(total, limit);
        if (!entries.isEmpty()) {
            Store.Entry last = entries.get(entries.size() - 1);
            sub += " · " + last.name + " " + last.cal;
        }
        v.setTextViewText(R.id.sub, sub);

        int[] texts = {R.id.label, R.id.plus, R.id.total, R.id.limit, R.id.sub};
        for (int id : texts) v.setTextColor(id, look.text);

        int progress = Math.min(total, limit);
        v.setViewVisibility(R.id.bar_light, look.darkBar ? View.GONE : View.VISIBLE);
        v.setViewVisibility(R.id.bar_dark, look.darkBar ? View.VISIBLE : View.GONE);
        v.setProgressBar(R.id.bar_light, limit, progress, false);
        v.setProgressBar(R.id.bar_dark, limit, progress, false);

        Intent open = new Intent(context, LogActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pi = PendingIntent.getActivity(context, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.root, pi);

        mgr.updateAppWidget(ids, v);
    }

    /** Wakes the widget shortly after midnight so it resets to 0 for the new day. */
    private static void scheduleMidnight(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Calendar next = Calendar.getInstance();
        next.add(Calendar.DAY_OF_YEAR, 1);
        next.set(Calendar.HOUR_OF_DAY, 0);
        next.set(Calendar.MINUTE, 0);
        next.set(Calendar.SECOND, 5);
        next.set(Calendar.MILLISECOND, 0);
        Intent i = new Intent(context, KcalWidget.class).setAction(ACTION_REFRESH);
        PendingIntent pi = PendingIntent.getBroadcast(context, 1, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.set(AlarmManager.RTC, next.getTimeInMillis(), pi);
    }
}
