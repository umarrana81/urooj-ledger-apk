package pk.urooj.ledger;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import androidx.core.content.FileProvider;
import com.getcapacitor.*;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.File;
import java.util.ArrayList;

@CapacitorPlugin(name = "Wa")
public class WaPlugin extends Plugin {
    @PluginMethod
    public void send(PluginCall call) {
        try {
            JSArray files = call.getArray("files", new JSArray());
            ArrayList<Uri> uris = new ArrayList<>();
            String type = "text/plain";
            for (int i = 0; i < files.length(); i++) {
                File f = new File(Uri.parse(files.getString(i)).getPath());
                type = f.getName().endsWith(".pdf") ? "application/pdf" : "image/jpeg";
                uris.add(FileProvider.getUriForFile(getContext(), getContext().getPackageName() + ".fileprovider", f));
            }
            Intent in = new Intent(uris.size() > 1 ? Intent.ACTION_SEND_MULTIPLE : Intent.ACTION_SEND);
            in.setType(type);
            in.putExtra("jid", call.getString("phone") + "@s.whatsapp.net");
            in.putExtra(Intent.EXTRA_TEXT, call.getString("text"));
            if (uris.size() > 1) in.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
            else if (uris.size() == 1) in.putExtra(Intent.EXTRA_STREAM, uris.get(0));
            in.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try {
                in.setPackage("com.whatsapp");
                getActivity().startActivity(in);
            } catch (ActivityNotFoundException e) {
                in.setPackage("com.whatsapp.w4b");
                getActivity().startActivity(in);
            }
            call.resolve();
        } catch (Exception e) {
            call.reject("Could not open WhatsApp: " + e.getMessage());
        }
    }
}
