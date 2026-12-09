package id.vibracheck.app;

import java.util.Arrays;

/** Pure Java DSP, independent of Android. SI units, seconds, Hz. */
public final class Signal {
    public static final class Result {
        public double fs, duration, rms, peak, crest, dominant, df, upper, jitter, gapRatio;
        public double[] time, freq, spectrum, axisRms = new double[3];
        public double[][] axes;
    }
    public static Result analyze(double[] t, double[][] raw, double sensorRange) {
        int m=t.length;
        if(m<128 || raw.length!=3) throw new IllegalArgumentException("Sampel terlalu sedikit.");
        for(double[] a:raw) if(a.length!=m) throw new IllegalArgumentException("Ukuran data tidak cocok.");
        double[] intervals=new double[m-1]; double sum=0,max=0;
        for(int i=0;i<m;i++) {
            if(!Double.isFinite(t[i])) throw new IllegalArgumentException("Timestamp tidak valid.");
            for(int a=0;a<3;a++) if(!Double.isFinite(raw[a][i]) || Math.abs(raw[a][i])>=0.98*sensorRange) throw new IllegalArgumentException("Sensor jenuh atau data tidak valid.");
            if(i>0) { double d=t[i]-t[i-1]; if(d<=0) throw new IllegalArgumentException("Timestamp tidak berurutan."); intervals[i-1]=d; sum+=d; max=Math.max(max,d); }
        }
        double[] sorted=intervals.clone(); Arrays.sort(sorted); double med=sorted[sorted.length/2];
        double dt=sum/(m-1), fs=1/dt, var=0;
        for(double d:intervals) var+=(d-dt)*(d-dt);
        double jitter=Math.sqrt(var/(m-1))/dt;
        if(fs<25 || max>4*med || jitter>0.35) throw new IllegalArgumentException("Sampling tidak stabil/lambat. Ulangi pengukuran.");
        int n=m; int fft=1; while(fft<n) fft<<=1;
        Result r=new Result(); r.fs=fs; r.duration=t[m-1]-t[0]; r.df=fs/n; r.upper=0.40*fs; r.jitter=jitter; r.gapRatio=max/med;
        r.time=new double[n]; r.axes=new double[3][n]; r.freq=new double[(int)Math.floor(r.upper*fft/fs)+1]; r.spectrum=new double[r.freq.length];
        int j=0; double sq=0, wsum=0;
        for(int i=0;i<n;i++) {
            double ti=t[0]+i*dt; r.time[i]=i*dt;
            while(j<m-2 && t[j+1]<ti) j++;
            double f=Math.max(0,Math.min(1,(ti-t[j])/(t[j+1]-t[j])));
            for(int a=0;a<3;a++) r.axes[a][i]=raw[a][j]+f*(raw[a][j+1]-raw[a][j]);
            wsum+=0.5-0.5*Math.cos(2*Math.PI*i/(n-1));
        }
        for(int a=0;a<3;a++) {
            double mean=0; for(double v:r.axes[a]) mean+=v/n;
            double ss=0; double[] re=new double[fft], im=new double[fft];
            for(int i=0;i<n;i++){ double v=r.axes[a][i]-mean; r.axes[a][i]=v; ss+=v*v; re[i]=v*(0.5-0.5*Math.cos(2*Math.PI*i/(n-1))); }
            r.axisRms[a]=Math.sqrt(ss/n); sq+=ss/n;
            fft(re,im);
            for(int k=0;k<r.freq.length;k++){ double amp=Math.hypot(re[k],im[k])*(k==0?1:2)/wsum; r.freq[k]=k*fs/fft; r.spectrum[k]+=amp*amp; }
        }
        r.rms=Math.sqrt(sq);
        for(int i=0;i<n;i++) r.peak=Math.max(r.peak,Math.sqrt(r.axes[0][i]*r.axes[0][i]+r.axes[1][i]*r.axes[1][i]+r.axes[2][i]*r.axes[2][i]));
        r.crest=r.rms>1e-12?r.peak/r.rms:0;
        int best=-1;
        for(int k=0;k<r.freq.length;k++){ r.spectrum[k]=Math.sqrt(r.spectrum[k]); if(r.freq[k]>=2 && (best<0||r.spectrum[k]>r.spectrum[best])) best=k; }
        r.dominant=best<0||r.spectrum[best]<0.005?Double.NaN:r.freq[best];
        if(Double.isFinite(r.dominant)&&best>0&&best<r.spectrum.length-1){ double l=r.spectrum[best-1], c=r.spectrum[best], h=r.spectrum[best+1], den=l-2*c+h; if(Math.abs(den)>1e-12) r.dominant+=Math.max(-0.5,Math.min(0.5,0.5*(l-h)/den))*fs/fft; }
        return r;
    }
    static void fft(double[] re,double[] im) {
        int n=re.length;
        for(int i=1,j=0;i<n;i++){int bit=n>>1; for(; (j&bit)!=0;bit>>=1)j^=bit; j^=bit; if(i<j){double v=re[i];re[i]=re[j];re[j]=v;v=im[i];im[i]=im[j];im[j]=v;}}
        for(int len=2;len<=n;len<<=1){double angle=-2*Math.PI/len,wr0=Math.cos(angle),wi0=Math.sin(angle);for(int i=0;i<n;i+=len){double wr=1,wi=0;for(int j=0;j<len/2;j++){int u=i+j,v=u+len/2;double a=wr*re[v]-wi*im[v],b=wr*im[v]+wi*re[v];re[v]=re[u]-a;im[v]=im[u]-b;re[u]+=a;im[u]+=b;double w=wr*wr0-wi*wi0;wi=wr*wi0+wi*wr0;wr=w;}}}
    }
    public static double[] baseline(double[] readings) {
        if(readings.length<5) throw new IllegalArgumentException("Minimal lima rekaman referensi.");
        double[] a=readings.clone(); for(double v:a) if(!Double.isFinite(v)||v<0) throw new IllegalArgumentException("Referensi tidak valid."); Arrays.sort(a);
        double median=median(a); for(int i=0;i<a.length;i++) a[i]=Math.abs(a[i]-median); Arrays.sort(a);
        return new double[]{median,1.4826*median(a)};
    }
    private static double median(double[] a){int n=a.length;return n%2==1?a[n/2]:(a[n/2-1]+a[n/2])/2;}
    public static String classify(double rms,double median,double sigma) {
        if(median<0.02) return "Referensi terlalu rendah";
        double scale=Math.max(sigma,Math.max(0.05*median,0.01)); double z=(rms-median)/scale;
        return z>=6?"Perubahan besar":z>=3?"Perubahan terdeteksi":"Dalam rentang referensi";
    }
}
