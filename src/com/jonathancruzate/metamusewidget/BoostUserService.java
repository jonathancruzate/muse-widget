package com.jonathancruzate.metamusewidget;

import android.content.Context;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

/**
 * BoostUserService: v5.5.0, the Shizuku UserService half of the
 * optional boost tier (docs/v5.5.0-shizuku-boost-2026-12-22.md).
 *
 * Shizuku instantiates this class in a shell-identity process
 * (uid 2000 when Shizuku was started over wireless debugging) and
 * hands its binder to ShizukuBoost in the app process. The surface
 * is deliberately one narrow verb: ping, which reports this
 * process uid and pid and does nothing else. This app is a
 * launcher front door; shell privilege gains its intent and
 * RemoteViews actions nothing, so no input, force-stop, or shell
 * verb exists here. There is no argv, no shell string, and no
 * reflection-by-name verb, ever.
 *
 * Hand-written Binder stub (the raw build has no AIDL step): the
 * descriptor and transaction code below are the whole contract,
 * shared with ShizukuBoost through these constants.
 */
public class BoostUserService extends Binder {

    public static final String DESCRIPTOR =
            "com.jonathancruzate.metamusewidget.IBoostService";
    public static final int TX_PING = IBinder.FIRST_CALL_TRANSACTION;
    /** Shizuku's reserved UserService destroy transaction. */
    private static final int TX_DESTROY = 16777114;

    @SuppressWarnings("unused")
    private final Context context;

    /** Shizuku instantiates with a Context constructor. */
    public BoostUserService(Context context) {
        this.context = context;
        attachInterface(null, DESCRIPTOR);
    }

    /** Called by Shizuku when the service is unbound for good. */
    public void destroy() {
        System.exit(0);
    }

    @Override
    protected boolean onTransact(int code, Parcel data, Parcel reply,
                                 int flags) throws RemoteException {
        if (code == TX_DESTROY) {
            destroy();
            return true;
        }
        if (code != TX_PING) {
            return super.onTransact(code, data, reply, flags);
        }
        data.enforceInterface(DESCRIPTOR);
        if (reply != null) {
            reply.writeNoException();
            reply.writeInt(1);
            reply.writeString("uid=" + android.os.Process.myUid()
                    + " pid=" + android.os.Process.myPid());
        }
        return true;
    }
}
