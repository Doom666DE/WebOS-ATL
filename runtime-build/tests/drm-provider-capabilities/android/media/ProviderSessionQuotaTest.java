package android.media;
public final class ProviderSessionQuotaTest {
    public static void main(String[] args) throws Exception {
        MediaDrm a = new MediaDrm(MediaDrm.CLEARKEY_UUID);
        MediaDrm b = new MediaDrm(AtlClearKey.COMMON_PSSH);
        byte[] first = a.openSession();
        b.openSession();
        int failures = 0;
        if(a.getOpenSessionCount()!=2 || b.getOpenSessionCount()!=2){System.out.println("FAIL shared count");failures++;}
        for(int i=0;i<14;i++) b.openSession();
        try {a.openSession(); System.out.println("FAIL provider limit not enforced");failures++;} catch(MediaDrmException expected){}
        a.closeSession(first);
        if(b.getOpenSessionCount()!=15){System.out.println("FAIL close updates shared count");failures++;}
        a.release();
        b.openSession();
        if(b.getOpenSessionCount()!=16){System.out.println("FAIL quota not reused after close");failures++;}
        try {b.openSession(); System.out.println("FAIL quota exceeded via UUID alias");failures++;} catch(MediaDrmException expected){}
        if(b.getOpenSessionCount()!=16){System.out.println("FAIL duplicate release changes quota");failures++;}
        b.release();
        if(b.getOpenSessionCount()!=0){System.out.println("FAIL all sessions released");failures++;}
        if(failures!=0) throw new AssertionError("failures="+failures);
        System.out.println("PASS: shared provider session quota");
    }
}
