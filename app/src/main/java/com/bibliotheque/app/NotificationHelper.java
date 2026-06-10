package com.bibliotheque.app;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationHelper {

    private static final String CHANNEL_ID = "bibliotheque_channel";
    private static final String CHANNEL_NAME = "Bibliothèque Notifications";
    private Context context;
    private NotificationManager notificationManager;

    public NotificationHelper(Context context) {
        this.context = context;
        notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        creerChannel();
    }

    private void creerChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications de la bibliothèque");
            notificationManager.createNotificationChannel(channel);
        }
    }

    public void envoyerNotification(String titre, String message, int id) {
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(titre)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        notificationManager.notify(id, builder.build());
    }

    public void verifierRetards(EmpruntDAO empruntDAO) {
        try {
            List<Emprunt> emprunts = empruntDAO.getTousLesEmprunts();
            int retards = 0;
            int bientotDus = 0;
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);
            Date aujourdhui = new Date();

            for (Emprunt emprunt : emprunts) {
                if (emprunt.getStatut().equals("en_cours")) {
                    try {
                        Date dateRetour = sdf.parse(emprunt.getDateRetourPrevue());
                        long diff = dateRetour.getTime() - aujourdhui.getTime();
                        long jours = diff / (1000 * 60 * 60 * 24);

                        if (jours < 0) {
                            retards++;
                        } else if (jours <= 2) {
                            bientotDus++;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            if (retards > 0) {
                envoyerNotification(
                        "⚠️ Emprunts en retard !",
                        retards + " emprunt(s) en retard. Veuillez les retourner !",
                        1
                );
            }

            if (bientotDus > 0) {
                envoyerNotification(
                        "📅 Retour bientôt !",
                        bientotDus + " emprunt(s) à rendre dans moins de 2 jours !",
                        2
                );
            }

            if (retards == 0 && bientotDus == 0 && emprunts.size() > 0) {
                envoyerNotification(
                        "📚 Bibliothèque",
                        emprunts.size() + " emprunt(s) en cours. Tout est à jour !",
                        3
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}