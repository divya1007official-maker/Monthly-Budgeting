package com.divya.passbook;

import android.app.Activity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.google.android.gms.auth.api.identity.AuthorizationRequest;
import com.google.android.gms.auth.api.identity.AuthorizationResult;
import com.google.android.gms.auth.api.identity.Identity;
import com.google.android.gms.common.api.Scope;
import java.util.Collections;

@CapacitorPlugin(name = "DriveAuth")
public class DriveAuthPlugin extends Plugin {
    private ActivityResultLauncher<IntentSenderRequest> launcher;
    private PluginCall pending;

    @Override
    public void load() {
        launcher = getActivity().registerForActivityResult(
            new ActivityResultContracts.StartIntentSenderForResult(), res -> {
                PluginCall call = pending;
                pending = null;
                if (call == null) return;
                if (res.getResultCode() != Activity.RESULT_OK) { call.reject("Sign-in cancelled"); return; }
                try {
                    done(call, Identity.getAuthorizationClient(getActivity()).getAuthorizationResultFromIntent(res.getData()));
                } catch (Exception e) { call.reject(e.getMessage()); }
            });
    }

    @PluginMethod
    public void token(PluginCall call) {
        AuthorizationRequest req = AuthorizationRequest.builder()
            .setRequestedScopes(Collections.singletonList(new Scope("https://www.googleapis.com/auth/drive.appdata")))
            .build();
        Identity.getAuthorizationClient(getActivity()).authorize(req)
            .addOnSuccessListener(r -> {
                if (!r.hasResolution()) { done(call, r); return; }
                if (!call.getBoolean("ask", false)) { call.reject("Sign-in needed"); return; }
                pending = call;
                launcher.launch(new IntentSenderRequest.Builder(r.getPendingIntent().getIntentSender()).build());
            })
            .addOnFailureListener(e -> call.reject(e.getMessage()));
    }

    private void done(PluginCall call, AuthorizationResult r) {
        JSObject out = new JSObject();
        out.put("token", r.getAccessToken());
        call.resolve(out);
    }
}
