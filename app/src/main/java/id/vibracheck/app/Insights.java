package id.vibracheck.app;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Presentation-level derivations; the original Signal algorithm is unchanged. */
public final class Insights {
    private Insights() {}
    public static double score(double rms, double median, double scaledMad) {
        return median < 0.02 ? Double.NaN : (rms-median)/Math.max(scaledMad,Math.max(0.05*median,0.01));
    }
    public static double change(double rms,double median) {
        return median < 0.02 ? Double.NaN : 100*(rms/median-1);
    }
    public static double[] axisShares(Signal.Result r) {
        double[] p=new double[3];
        if(r.rms>1e-12) for(int i=0;i<3;i++) p[i]=100*Math.pow(r.axisRms[i]/r.rms,2);
        return p;
    }
    /** Local maxima, sorted by amplitude, restricted to the original analysis band.
     * Suppress neighboring peaks within two nominal bins (Hann main lobe). */
    public static List<double[]> peaks(Signal.Result r,int limit) {
        List<double[]> candidates=new ArrayList<>(), out=new ArrayList<>();
        if(limit<=0) return out;
        for(int i=1;i<r.freq.length-1;i++) {
            if(r.freq[i]<2 || r.freq[i]>r.upper) continue;
            double a=r.spectrum[i];
            if(a>=0.005 && a>=r.spectrum[i-1] && a>r.spectrum[i+1]) candidates.add(new double[]{r.freq[i],a});
        }
        candidates.sort(Comparator.comparingDouble((double[] a)->a[1]).reversed());
        if(candidates.isEmpty()) return out;
        double floor=Math.max(0.005,candidates.get(0)[1]*0.05);
        for(double[] a:candidates) {
            if(a[1]<floor) break;
            boolean separated=true;
            for(double[] b:out) if(Math.abs(a[0]-b[0])<2*r.df) separated=false;
            if(separated) out.add(a);
            if(out.size()>=limit) break;
        }
        return out;
    }
}
