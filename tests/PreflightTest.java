import com.jobmvn.app.RoutePolicy;
import com.jobmvn.app.CareerMath;
import java.math.BigDecimal;
public class PreflightTest {
 public static void main(String[] args){int n=0;
 String p="https://jobmvn.com/jobs/resume-builder",u="blob:https://jobmvn.com/12345678-1234-1234-1234-123456789012";
 String[][] yes={{p,u},{p+"?template=modern",u}};for(String[] v:yes){if(!RoutePolicy.isResumeBlob(v[0],v[1]))throw new AssertionError(v[1]);n++;}
 String[][] no={{"https://jobmvn.com/jobs",u},{p,u.replace("jobmvn.com","evil.test")},{p,u.replace("jobmvn.com","www.jobmvn.com")},{p,u+"?code=secret"},{p,"file:///tmp/x.pdf"},{p,"blob:https://jobmvn.com/anything"}};for(String[] v:no){if(RoutePolicy.isResumeBlob(v[0],v[1]))throw new AssertionError(v[1]);n++;}
 if(!RoutePolicy.publicShareURL("https://jobmvn.com/jobs/fairs/abc?token=secret#private").equals("https://jobmvn.com/jobs/fairs/abc"))throw new AssertionError("share query");n++;
 for(String x:new String[]{"https://jobmvn.com/candidate/profile?token=secret","https://jobmvn.com/auth/callback?code=secret","https://jobmvn.com/admin","https://evil.test/jobs"}){if(!RoutePolicy.publicShareURL(x).isEmpty())throw new AssertionError(x);n++;}
 BigDecimal[] x=CareerMath.estimate("15000","52","100","2500","1800");if(!x[0].toPlainString().equals("5200.00")||!x[1].toPlainString().equals("22700.00")||!x[2].toPlainString().equals("20900.00"))throw new AssertionError("salary");n++;
 for(String[] a:new String[][]{{"-1","0","0","0","0"},{"100","745","1","0","0"},{"100","0","0","0","101"},{"1e4","0","0","0","0"},{"100.001","0","0","0","0"}}){try{CareerMath.estimate(a[0],a[1],a[2],a[3],a[4]);throw new AssertionError("invalid amounts");}catch(IllegalArgumentException ok){n++;}}
 System.out.println(n+" additional preflight checks passed");
 }
}
