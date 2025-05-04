package com.av.avmessenger;

import static com.av.avmessenger.chatwindo.reciverIImg;
import static com.av.avmessenger.chatwindo.senderImg;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class messagesAdpter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    Context context;
    ArrayList<msgModelclass> messagesAdpterArrayList;
    int ITEM_SEND = 1;
    int ITEM_RECIVE = 2;

    public messagesAdpter(Context context, ArrayList<msgModelclass> messagesAdpterArrayList) {
        this.context = context;
        this.messagesAdpterArrayList = messagesAdpterArrayList;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == ITEM_SEND) {
            View view = LayoutInflater.from(context).inflate(R.layout.sender_layout, parent, false);
            return new senderVierwHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.reciver_layout, parent, false);
            return new reciverViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        msgModelclass messages = messagesAdpterArrayList.get(position);

        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                new AlertDialog.Builder(context).setTitle("Delete")
                        .setMessage("Are you sure you want to delete this message?")
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                deleteMessage(messages); // Pass the selected message
                            }
                        })
                        .setNegativeButton("No", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                dialogInterface.dismiss();
                            }
                        }).show();
                return true; // Indicate that the long click was handled
            }
        });

        if (holder.getClass() == senderVierwHolder.class) {
            senderVierwHolder viewHolder = (senderVierwHolder) holder;
            viewHolder.msgtxt.setText(messages.getMessage());
            Picasso.get().load(senderImg).into(viewHolder.circleImageView);
        } else {
            reciverViewHolder viewHolder = (reciverViewHolder) holder;
            viewHolder.msgtxt.setText(messages.getMessage());
            Picasso.get().load(reciverIImg).into(viewHolder.circleImageView);
        }
    }

    private void deleteMessage(msgModelclass message) {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Get sender and receiver IDs from the message object
        String senderId = message.getSenderid();  // Sender of the message
        String receiverId = message.getReceiverid();  // Receiver of the message

        // Construct senderRoom and receiverRoom using the senderId and receiverId
        String senderRoom = senderId + receiverId;
        String receiverRoom = receiverId + senderId;

        // Get the current time
        long currentTime = System.currentTimeMillis();
        long timeDifference = currentTime - message.getTimestamp();

        // If the current user is the sender
        if (currentUserId.equals(senderId)) {
            if (timeDifference <= 60000) {
                // Allow deletion from both sides if within 1 minute
                deleteFromBothSides(senderRoom, receiverRoom, message);
            } else {
                // Time limit exceeded: delete from sender's side only
                database.getReference().child("chats").child(senderRoom).child("messages").child(message.getMessageId())
                        .removeValue().addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Log.d("Firebase", "Message deleted from sender's side only (time limit exceeded).");
                                messagesAdpterArrayList.remove(message);
                                notifyDataSetChanged();  // Update the UI
                            } else {
                                Log.e("FirebaseError", "Failed to delete message from sender's side.");
                            }
                        });
            }
        } else if (currentUserId.equals(receiverId)) {
            // If the current user is the receiver, delete only from their side
            database.getReference().child(receiverRoom).child("messages").child(message.getMessageId())
                    .removeValue().addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Log.d("Firebase", "Message deleted from receiver's room successfully.");
                            messagesAdpterArrayList.remove(message);
                            notifyDataSetChanged();  // Update the UI
                        } else {
                            Log.e("FirebaseError", "Failed to delete message from receiver's room.");
                        }
                    });
        }
    }

    // Helper method for deleting from both sides
    private void deleteFromBothSides(String senderRoom, String receiverRoom, msgModelclass message) {
        FirebaseDatabase database = FirebaseDatabase.getInstance();

        database.getReference().child("chats").child(senderRoom).child("messages").child(message.getMessageId())
                .removeValue().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Delete from receiver's room
                        database.getReference().child("chats").child(receiverRoom).child("messages").child(message.getMessageId())
                                .removeValue().addOnCompleteListener(task1 -> {
                                    if (task1.isSuccessful()) {
                                        Log.d("Firebase", "Message deleted from both sides successfully.");
                                        messagesAdpterArrayList.remove(message);
                                        notifyDataSetChanged();  // Update the UI
                                    } else {
                                        Log.e("FirebaseError", "Failed to delete message from receiver's room.");
                                    }
                                });
                    } else {
                        Log.e("FirebaseError", "Failed to delete message from sender's room.");
                    }
                });
    }

    @Override
    public int getItemCount() {
        return messagesAdpterArrayList.size();
    }

    @Override
    public int getItemViewType(int position) {
        msgModelclass messages = messagesAdpterArrayList.get(position);
        if (FirebaseAuth.getInstance().getCurrentUser().getUid().equals(messages.getSenderid())) {
            return ITEM_SEND;
        } else {
            return ITEM_RECIVE;
        }
    }

    class senderVierwHolder extends RecyclerView.ViewHolder {
        CircleImageView circleImageView;
        TextView msgtxt;

        public senderVierwHolder(@NonNull View itemView) {
            super(itemView);
            circleImageView = itemView.findViewById(R.id.profilerggg);
            msgtxt = itemView.findViewById(R.id.msgsendertyp);
        }
    }

    class reciverViewHolder extends RecyclerView.ViewHolder {
        CircleImageView circleImageView;
        TextView msgtxt;

        public reciverViewHolder(@NonNull View itemView) {
            super(itemView);
            circleImageView = itemView.findViewById(R.id.pro);
            msgtxt = itemView.findViewById(R.id.recivertextset);
        }
    }
}
