package app.kcal.widget;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Date;
import java.util.List;

public class LogActivity extends Activity {
    private EditText input;
    private ListView list;
    private TextView empty;
    private View header;
    private TextView hTotal;
    private TextView hSub;
    private List<Store.Entry> entries;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_log);

        DisplayMetrics dm = getResources().getDisplayMetrics();
        getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, (int) (dm.heightPixels * 0.75f));

        input = (EditText) findViewById(R.id.input);
        list = (ListView) findViewById(R.id.list);
        empty = (TextView) findViewById(R.id.empty);
        header = findViewById(R.id.header);
        hTotal = (TextView) findViewById(R.id.h_total);
        hSub = (TextView) findViewById(R.id.h_sub);
        Button add = (Button) findViewById(R.id.add);

        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submit();
            }
        });
        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    submit();
                    return true;
                }
                return false;
            }
        });
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, final int position, long id) {
                confirmDelete(position);
            }
        });
        input.requestFocus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void submit() {
        Store.Entry e = Store.parse(input.getText().toString());
        if (e == null) {
            Toast.makeText(this, "Write a food and its calories, e.g. \"banana 105\"", Toast.LENGTH_SHORT).show();
            return;
        }
        Store.add(this, e);
        input.setText("");
        reload();
        KcalWidget.refreshAll(this);
    }

    private void confirmDelete(final int position) {
        Store.Entry e = entries.get(position);
        new AlertDialog.Builder(this)
                .setMessage("Delete \"" + e.name + "\" (" + e.cal + " kcal)?")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        Store.remove(LogActivity.this, position);
                        reload();
                        KcalWidget.refreshAll(LogActivity.this);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void reload() {
        entries = Store.today(this);
        int total = Store.total(entries);
        Store.Look look = Store.lookFor(total);
        header.setBackgroundResource(look.pillBg);
        hTotal.setTextColor(look.text);
        hSub.setTextColor(look.text);
        hTotal.setText(Store.fmt(total) + " / " + Store.fmt(Store.LIMIT) + " kcal");
        hSub.setText(Store.remainingText(total) + " today");
        empty.setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);
        list.setAdapter(new EntryAdapter());
        if (!entries.isEmpty()) list.setSelection(entries.size() - 1);
    }

    private final class EntryAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return entries.size();
        }

        @Override
        public Object getItem(int position) {
            return entries.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convert, ViewGroup parent) {
            View v = convert != null ? convert
                    : getLayoutInflater().inflate(R.layout.item_entry, parent, false);
            Store.Entry e = entries.get(position);
            ((TextView) v.findViewById(R.id.time)).setText(
                    DateFormat.getTimeFormat(LogActivity.this).format(new Date(e.time)));
            ((TextView) v.findViewById(R.id.name)).setText(e.name);
            ((TextView) v.findViewById(R.id.cal)).setText(Store.fmt(e.cal));
            return v;
        }
    }
}
