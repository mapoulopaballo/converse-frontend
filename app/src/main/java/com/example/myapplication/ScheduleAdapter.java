package com.example.myapplication;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ViewHolder> {
    private final List<ScheduleCell> cellList;

    private float scaleFactor = 1.0F;

    private final android.os.Handler chevronHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable hideChevronsRunnable;

    private static final String HH_MM_PATTERN = "^\\d{2}:\\d{2}$";

    //
    public interface OnTaskPatchRequestListener {
        void onPatchTask(Long taskId , TaskUpdateRequestDto updatedBody , BaseActivity.OnTaskUpdateCallback callback);
    }

    private OnTaskPatchRequestListener taskPatchListener;

    public void setOnTaskPatchRequestListener(OnTaskPatchRequestListener listener) {
        this.taskPatchListener = listener;
    }
    //

    public ScheduleAdapter(List<ScheduleCell> cellList) {
        this.cellList = cellList;
    }

    public void setScaleFactor(float scaleFactor) {
        this.scaleFactor = scaleFactor;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent , int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_schedule_cell , parent , false);

        return new ViewHolder(view);
    }

    @Override
    public  void onBindViewHolder(@NonNull ViewHolder holder , int position) {
        ScheduleCell cell = cellList.get(position);

        String cellText = cell.getText();
        holder.tvTitle.setText(cell.getText());
        holder.tvTitle.setTextColor(cell.getTextColor());

        GradientDrawable background = (GradientDrawable) holder.container.getBackground().mutate();

        int originalColor = cell.getBackgroundColor();
        int alpha = 100;
        int translucentColor = androidx.core.graphics.ColorUtils.setAlphaComponent(originalColor , alpha);
        background.setColor(translucentColor);

      int column = position % 8;
      float density = holder.itemView.getContext().getResources().getDisplayMetrics().density;

      int scaleHeight = (int) (52 * density * scaleFactor);
      ViewGroup.LayoutParams layoutParams = holder.itemView.getLayoutParams();
      if(layoutParams != null) {
          layoutParams.height = scaleHeight;
          holder.itemView.setLayoutParams(layoutParams);
      }
      else {
          RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT , scaleHeight);
          holder.itemView.setLayoutParams(params);
      }

      float baseTextSizeSp = 11F;
      float scaleTextSize = Math.min(baseTextSizeSp * scaleFactor , 18F);
      holder.tvTitle.setTextSize(scaleTextSize);

        LinearLayout containerLayout = holder.container;
        containerLayout.setOrientation(LinearLayout.HORIZONTAL);

        View accentBar = holder.itemView.findViewWithTag("dynamic_accent_bar");
        if(accentBar == null) {
            accentBar = new View(holder.itemView.getContext());
            accentBar.setTag("dynamic_accent_bar");

            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams((int) (4 * holder.itemView.getContext().getResources().getDisplayMetrics().density) , ViewGroup.LayoutParams.MATCH_PARENT);

            accentBar.setLayoutParams(barParams);containerLayout.addView(accentBar , 0);

            ViewGroup.LayoutParams tvParams = holder.tvTitle.getLayoutParams();
            if(tvParams instanceof LinearLayout.LayoutParams linearParams) {
                linearParams.width = 0;
                linearParams.weight = 1.0F;
                holder.tvTitle.setLayoutParams(linearParams);
            }
        }

      boolean isHeaderRow = getItemCount() == 8 || (position >= 1 && position <= 7);
        boolean isEventCell = !isHeaderRow && column > 0 && cellText != null && !cellText.trim().isEmpty();

        if (isEventCell) {
            accentBar.setVisibility(View.VISIBLE);
            accentBar.setBackgroundColor(originalColor);
        } else {
            accentBar.setVisibility(View.GONE);
        }

      if(isHeaderRow && column > 0 && cellText != null) {
          String todayNumber = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd" , Locale.ENGLISH));

          if(cellText.contains(todayNumber)) {
              SpannableString spannable = new SpannableString(cellText);
              int startIndex = cellText.indexOf(todayNumber);

              if(startIndex != -1) {
                  spannable.setSpan(new RoundedBackgroundSpan(Color.parseColor("#2575D0") , Color.WHITE , 5) , startIndex , startIndex + todayNumber.length() , Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                  holder.tvTitle.setText(spannable);
              }
          }
      }

      if(isHeaderRow || column == 0) {
          if(column == 0) {
              holder.tvTitle.setGravity(Gravity.TOP | Gravity.END);

              if(position == 0) {
                  holder.itemView.setTranslationY(-12F * density);
              }
              else {
                  holder.itemView.setTranslationY(-17F * density);
              }
              holder.itemView.setOnClickListener(null);
              holder.itemView.setClickable(false);
          }
      }
      else {
          holder.itemView.setTranslationY(0F);
          holder.tvTitle.setGravity(Gravity.TOP | Gravity.CENTER);

          boolean hasTaskText = cell.getText() != null && !cell.getText().trim().isEmpty();

         if(hasTaskText) {
             holder.itemView.setClickable(true);
             holder.itemView.setOnClickListener(view -> showExpandedCellDialog(view.getContext() , cell ,  this , position));
         }
         else {
             holder.itemView.setOnClickListener(null);
             holder.itemView.setClickable(false);
         }
      }
    }

    private void showExpandedCellDialog(Context context , ScheduleCell cell , RecyclerView.Adapter<ScheduleAdapter.ViewHolder> adapter , int position) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        float density = context.getResources().getDisplayMetrics().density;

        List<ScheduleCell> hourTasks = cell.getSameHourTasks();
        if(hourTasks == null || hourTasks.isEmpty()) {
            hourTasks = Collections.singletonList(cell);
        }

        final List<ScheduleCell> tasksInHour = hourTasks;
        final int [] activeIndex = {0};

        LinearLayout dialogRootContainer = new LinearLayout(context);
        dialogRootContainer.setOrientation(LinearLayout.VERTICAL);
        dialogRootContainer.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT , ViewGroup.LayoutParams.WRAP_CONTENT));

        ImageView editIcon = new ImageView(context);
        editIcon.setImageResource(R.drawable.ic_edit);
        editIcon.setColorFilter(Color.parseColor("#808080"));
        editIcon.setContentDescription("Edit task");
        editIcon.setClickable(true);
        editIcon.setFocusable(true);

        int editIconSize = (int) (35 * density);
        LinearLayout.LayoutParams editIconParams = new LinearLayout.LayoutParams(editIconSize , editIconSize);

        editIconParams.gravity = Gravity.END;
        editIconParams.setMargins(0 , 0 , (int) (4 * density) , (int) (15 * density));
        editIcon.setLayoutParams(editIconParams);

        CardView cardView =  new CardView(context);
        cardView.setCardElevation(12F);
        cardView.setRadius(16F);

        LinearLayout rootHorizontalLayout = new LinearLayout(context);
        rootHorizontalLayout.setOrientation(LinearLayout.HORIZONTAL);
        rootHorizontalLayout.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT , ViewGroup.LayoutParams.MATCH_PARENT));

        View dialogAccentBar = new View(context);
        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams((int) (8 * context.getResources().getDisplayMetrics().density) , LinearLayout.LayoutParams.MATCH_PARENT);

        dialogAccentBar.setLayoutParams(barParams);
        dialogAccentBar.setBackgroundColor(cell.getBackgroundColor());
        rootHorizontalLayout.addView(dialogAccentBar);

        int originalColor = cell.getBackgroundColor();
        int alpha = 100;
        int translucentColor = androidx.core.graphics.ColorUtils.setAlphaComponent(originalColor , alpha);
        cardView.setCardBackgroundColor(translucentColor);

        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(0 , ViewGroup.LayoutParams.MATCH_PARENT , 1.0F);

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16 ,16, 16 ,16);
        layout.setLayoutParams(contentParams);

        LinearLayout topRightIconsBar = getLinearLayout(context, density);

        ImageView chevronView = new ImageView(context);
        chevronView.setImageResource(R.drawable.ic_chevron_down);
        chevronView.setColorFilter(android.graphics.Color.parseColor("#FDFDFD"));
        int iconSize = (int) (24 * context.getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams chevronParams = new LinearLayout.LayoutParams(iconSize , iconSize);
        chevronParams.setMargins(8 ,  0 , 8 , 0);
        chevronView.setLayoutParams(chevronParams);
        topRightIconsBar.addView(chevronView);

        ImageView paletteIcon = new ImageView(context);
        paletteIcon.setImageResource(R.drawable.ic_palette);
        LinearLayout.LayoutParams paletteParams = new LinearLayout.LayoutParams(iconSize , iconSize);
        paletteIcon.setLayoutParams(paletteParams);
        topRightIconsBar.addView(paletteIcon);

        TextView textView = new TextView(context);
        textView.setText(cell.getText());
        textView.setTextColor(cell.getTextColor());
        textView.setTextSize(20F);
        textView.setTypeface(null , Typeface.BOLD);

        FrameLayout dialogFrame = new FrameLayout(context);
        dialogFrame.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT , ViewGroup.LayoutParams.MATCH_PARENT));
        dialogFrame.addView(rootHorizontalLayout);

        int navIconSize = (int) (18F * density);
        int navMargin = (int) (8 * density);

        ImageView leftChevron = new ImageView(context);
        leftChevron.setColorFilter(android.graphics.Color.parseColor("#FDFDFD"));
        leftChevron.setImageResource(R.drawable.ic_chevron_left);
        leftChevron.setContentDescription(context.getString(R.string.cd_previous_tasks));
        FrameLayout.LayoutParams leftNavParams = new FrameLayout.LayoutParams(navIconSize , navIconSize);
        leftNavParams.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
        leftNavParams.setMarginStart(navMargin);
        leftChevron.setLayoutParams(leftNavParams);
        leftChevron.setVisibility(View.GONE);
        dialogFrame.addView(leftChevron);

        ImageView rightChevron = new ImageView(context);
        rightChevron.setColorFilter(android.graphics.Color.parseColor("#FDFDFD"));
        rightChevron.setImageResource(R.drawable.ic_chevron_right);
        rightChevron.setContentDescription(context.getString(R.string.cd_next_task));
        FrameLayout.LayoutParams rightNavParams = new FrameLayout.LayoutParams(navIconSize , navIconSize);
        rightNavParams.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        rightNavParams.setMarginEnd(navMargin);
        rightChevron.setLayoutParams(rightNavParams);
        rightChevron.setVisibility(View.GONE);
        dialogFrame.addView(rightChevron);

        dialogFrame.addView(topRightIconsBar);
        rootHorizontalLayout.addView(layout);

        layout.addView(textView);
        cardView.addView(dialogFrame);

        dialogRootContainer.addView(editIcon);
        dialogRootContainer.addView(cardView);
        dialog.setContentView(dialogRootContainer);

        Runnable refreshTaskView = () -> {
            ScheduleCell current  = tasksInHour.get(activeIndex[0]);

            String bodyText = current.getText() != null ? current.getText() : "";
            String timeText = current.getTime() != null ? current.getTime().trim() : "";

            if(!timeText.isEmpty() && !bodyText.startsWith(timeText)) {
                bodyText = timeText + "\n\n" + bodyText;
            }

            textView.setText(bodyText);
            textView.setTextColor(current.getTextColor());

            int currentBg = current.getBackgroundColor();
            dialogAccentBar.setBackgroundColor(currentBg);
            int currentTranslucent = ColorUtils.setAlphaComponent(currentBg , alpha);
            cardView.setCardBackgroundColor(currentTranslucent);

            updateChevronsForIndex(leftChevron , rightChevron , activeIndex[0] , tasksInHour.size() );
        };

        leftChevron.setOnClickListener(v -> {
            if(activeIndex[0] > 0) {
                activeIndex[0]--;
                refreshTaskView.run();
            }
        });

        rightChevron.setOnClickListener(v -> {
            if(activeIndex[0] < tasksInHour.size() - 1) {
                activeIndex[0]++;
                refreshTaskView.run();
            }
        });

        View.OnClickListener showColorPickerListener = v -> showColorPickerPopup(context , paletteIcon , tasksInHour.get(activeIndex[0]) , cardView , dialogAccentBar , adapter , position);
        paletteIcon.setOnClickListener(showColorPickerListener);
        chevronView.setOnClickListener(showColorPickerListener);

        dialog.setOnDismissListener(d -> {
            if(hideChevronsRunnable != null) {
                chevronHandler.removeCallbacks(hideChevronsRunnable);
            }
        });

        editIcon.setOnClickListener(v -> {
            ScheduleCell currentTask = tasksInHour.get(activeIndex[0]);

            Dialog editDialog = new Dialog(context);
            editDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            editDialog.setContentView(R.layout.editing_layout);

            if(editDialog.getWindow() != null) {
                editDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                editDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT , ViewGroup.LayoutParams.MATCH_PARENT);
            }

            TextView tvCancel = editDialog.findViewById(R.id.tvCancel);
            View tvSave = editDialog.findViewById(R.id.tvSave);
            EditText etTaskTitle2 = editDialog.findViewById(R.id.etTaskTitle2);
            EditText etReminderTime2 = editDialog.findViewById(R.id.etReminderTime2);

            String originalTitle = currentTask.getText() != null ? currentTask.getText().trim() : "";
            String originalTime = currentTask.getTime() != null ? currentTask.getTime().trim() : "";

            if(currentTask.getText() != null) {
                etTaskTitle2.setText(currentTask.getText());
            }

            if(currentTask.getTime() != null) {
                etReminderTime2.setText(currentTask.getTime());
            }

            tvCancel.setOnClickListener(cancelView -> editDialog.dismiss());

            tvSave.setOnClickListener(saveView -> {
                String updatedTitle = etTaskTitle2.getText().toString().trim();
                String updatedTime = etReminderTime2.getText().toString().trim();

                if(updatedTitle.isEmpty() || updatedTime.isEmpty()) {
                    Toast.makeText(context , "Please fill in all fields" , Toast.LENGTH_SHORT).show();
                    return;
                }

                String timeError = validateTimeHhMm24h(updatedTime);
                if(timeError != null) {
                    Toast.makeText(context , timeError , Toast.LENGTH_LONG).show();
                }

                if(updatedTitle.equals(originalTitle) && updatedTime.equals(originalTime)) {
                    Toast.makeText(context , "No changes made to either the task or the time" , Toast.LENGTH_SHORT).show();
                }

                Long taskId = currentTask.getTaskId();
                if(taskId == null) {
                    Toast.makeText(context , "Missing task ID; cannot update on server" , Toast.LENGTH_SHORT).show();
                    return;
                }

                if(taskPatchListener == null) {
                    Toast.makeText(context , "Update handler not attached" , Toast.LENGTH_SHORT).show();
                    return;
                }

                saveView.setEnabled(false);
                TaskUpdateRequestDto updateBody = new TaskUpdateRequestDto(updatedTitle , updatedTime);

                taskPatchListener.onPatchTask(taskId, updateBody, new BaseActivity.OnTaskUpdateCallback() {
                    @Override
                    public void onSuccess(EventResponseDto saved) {
                        saveView.setEnabled(true);

                        String finalTitle = (saved != null  && saved.getTitle() != null ) ? saved.getTitle() : updatedTitle;
                        String finalTime = (saved != null && saved.getReminderTime() != null) ? saved.getReminderTime() : updatedTime;

                        currentTask.setText(finalTitle);
                        currentTask.setTime(finalTime);

                        refreshTaskView.run();
                        if(adapter != null && position != RecyclerView.NO_POSITION) {
                            adapter.notifyItemChanged(position);
                        }

                        Toast.makeText(context , "Task updated" , Toast.LENGTH_SHORT).show();
                        editDialog.dismiss();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        saveView.setEnabled(true);
                        Toast.makeText(context , errorMessage , Toast.LENGTH_SHORT).show();
                    }
                });
            });

            editDialog.show();
        });

        if(dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(dialog.getWindow().getAttributes());
            lp.width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.75);
            lp.height = (int) (context.getResources().getDisplayMetrics().heightPixels * 0.30);
            dialog.getWindow().setAttributes(lp);
        }

        refreshTaskView.run();
        dialog.setCanceledOnTouchOutside(true);
        dialog.show();
    }

    @NonNull
    private static LinearLayout getLinearLayout(Context context, float density) {
        LinearLayout topRightIconsBar = new LinearLayout(context);
        topRightIconsBar.setOrientation(LinearLayout.HORIZONTAL);
        topRightIconsBar.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout.LayoutParams iconsBarParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT , ViewGroup.LayoutParams.WRAP_CONTENT , Gravity.TOP | Gravity.END);

        int topRightMargin = (int) (12 * density);
        iconsBarParams.setMargins(0 , topRightMargin , topRightMargin , 0);
        topRightIconsBar.setLayoutParams(iconsBarParams);
        return topRightIconsBar;
    }

    private void showColorPickerPopup(Context context , View anchorView , ScheduleCell cell , CardView cardView , View dialogAccentBar , RecyclerView.Adapter<ScheduleAdapter.ViewHolder> adapter , int position ) {
        LinearLayout popupLayout = new LinearLayout(context);
        popupLayout.setOrientation(LinearLayout.VERTICAL);

        popupLayout.setPadding(24 , 24 , 24 , 24);
        popupLayout.setBackgroundColor(Color.parseColor("#1E1E2C"));

        TextView titleView = new TextView(context);
        titleView.setText(context.getString(R.string.event_color_title));
        titleView.setTextColor(Color.parseColor("#A0A0A0"));
        titleView.setTextSize(12F);
        titleView.setTypeface(null , Typeface.BOLD);
        popupLayout.addView(titleView);

        int [] colors = {
                Color.parseColor("#FF2722") , Color.parseColor("#FF9800") , Color.parseColor("#FFEB3B") ,
                Color.parseColor("#4CAF50") , Color.parseColor("#2196F3") , Color.parseColor("#9C27B0") ,
                Color.parseColor("#009688") , Color.parseColor("#00BCD4") , Color.parseColor("#E91E63") ,
                Color.parseColor("#FFFFFF") , Color.parseColor("#8B5A2B") , Color.parseColor("#6E161E")
        };

        GridLayout colorGrid = new GridLayout(context);
        colorGrid.setColumnCount(3);
        colorGrid.setRowCount(3);
        colorGrid.setPadding(0 , 16 , 0 , 16);

        for(int color : colors) {
            View colorCircle = new View(context);
            int size = (int) (40 * context.getResources().getDisplayMetrics().density);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = size;
            params.height = size;
            params.setMargins(12 , 12 , 12 , 12);
            colorCircle.setLayoutParams(params);

            colorCircle.setBackgroundColor(color);

            colorCircle.setOnClickListener(v -> {
                cell.setBackgroundColor(color);

                android.content.SharedPreferences prefs = context.getSharedPreferences("CalendarPrefs" , Context.MODE_PRIVATE);
                String eventKey = cell.getTime() + "_" + cell.getText();
                prefs.edit().putInt(eventKey , color).apply();

                int newTranslucent = androidx.core.graphics.ColorUtils.setAlphaComponent(color , 100);
                cardView.setCardBackgroundColor(newTranslucent);
                dialogAccentBar.setBackgroundColor(color);

                adapter.notifyItemChanged(position);
            });
            colorGrid.addView(colorCircle);
        }
        popupLayout.addView(colorGrid);

        PopupWindow popupWindow = new PopupWindow(popupLayout , ViewGroup.LayoutParams.WRAP_CONTENT , ViewGroup.LayoutParams.WRAP_CONTENT , true);
        popupWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popupWindow.showAsDropDown(anchorView , 0 , 10);
    }

    private String validateTimeHhMm24h(String timeStr) {
        if(!timeStr.matches(HH_MM_PATTERN)) {
            return  "Please write the time in this format \"HH:mm\" (e.g 23:55)";
        }

        String [] parts = timeStr.split(":");
        int hour;
        int minute;
        try {
            hour = Integer.parseInt(parts[0]);
            minute = Integer.parseInt(parts[1]);
        } catch(NumberFormatException e) {
            return "Invalid time.Please type in valid time format";
        }

        if(hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            return  "Invalid time.Please type in valid time format";
        }

        return null;
    }

    public  void updateChevronsForIndex(@NonNull android.widget.ImageView leftChevron , @NonNull android.widget.ImageView rightChevron , int currentIndex , int totalTasks) {
        if(hideChevronsRunnable != null) {
            chevronHandler.removeCallbacks(hideChevronsRunnable);
        }

        if(totalTasks <= 1) {
            leftChevron.setVisibility(View.GONE);
            rightChevron.setVisibility(View.GONE);
            return;
        }

        boolean showLeft = currentIndex > 0;
        boolean showRight = currentIndex < totalTasks - 1;

        leftChevron.setVisibility(showLeft ? View.VISIBLE : View.GONE);
        rightChevron.setVisibility(showRight ? View.VISIBLE : View.GONE);

        hideChevronsRunnable = () -> {
            leftChevron.setVisibility(View.GONE);
            rightChevron.setVisibility(View.GONE);
        };
        chevronHandler.postDelayed(hideChevronsRunnable , 5000L);
    }

    @Override
    public int getItemCount() {
        return  cellList.size();
    }

    public static class ViewHolder extends  RecyclerView.ViewHolder {
        LinearLayout container;
        TextView tvTitle;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            container = itemView.findViewById(R.id.cellContainer);
            tvTitle = itemView.findViewById(R.id.tvCellTitle);
        }
    }

}








