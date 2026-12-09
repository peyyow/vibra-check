package id.vibracheck.app;
import java.util.*;
public class InsightsTest {
    static int count=0;
    static void check(String s,boolean ok){if(!ok)throw new AssertionError(s);System.out.println("PASS "+s);count++;}
    static boolean near(double a,double b,double t){return Math.abs(a-b)<t;}
    public static void main(String[] args){
        int n=2000;double[] t=new double[n];double[][] a=new double[3][n];
        for(int i=0;i<n;i++){t[i]=i/200.;a[0][i]=.8*Math.sin(2*Math.PI*25*t[i]);a[1][i]=.3*Math.sin(2*Math.PI*50*t[i]);a[2][i]=9.81+.1*Math.sin(2*Math.PI*25*t[i]);}
        Signal.Result r=Signal.analyze(t,a,40);double[] shares=Insights.axisShares(r);
        check("axis shares sum to 100%",near(shares[0]+shares[1]+shares[2],100,1e-8));
        check("X squared RMS contribution",near(shares[0],100*.64/.74,1e-8));
        check("Y squared RMS contribution",near(shares[1],100*.09/.74,1e-8));
        List<double[]> peaks=Insights.peaks(r,5);
        check("two distinct peaks found",peaks.size()==2);
        check("first peak near 25 Hz",near(peaks.get(0)[0],25,.11));
        check("second peak near 50 Hz",near(peaks.get(1)[0],50,.11));
        check("peaks descending amplitude",peaks.get(0)[1]>peaks.get(1)[1]);
        check("peak list limit",Insights.peaks(r,1).size()==1&&Insights.peaks(r,0).isEmpty());
        check("score consistent with thresholds",near(Insights.score(.65,.5,.014826),6,1e-8));
        check("percentage change",near(Insights.change(.65,.5),30,1e-8));
        check("low baseline score unavailable",Double.isNaN(Insights.score(.1,.001,0)));
        check("low baseline change unavailable",Double.isNaN(Insights.change(.1,.001)));
        double[][] still=new double[3][n];Arrays.fill(still[2],9.81);Signal.Result flat=Signal.analyze(t,still,40);
        check("no peaks for stationary signal",Insights.peaks(flat,5).isEmpty());
        check("zero axis shares for stationary signal",Arrays.equals(Insights.axisShares(flat),new double[3]));
        System.out.println("TOTAL "+count+" insight checks passed.");
    }
}
