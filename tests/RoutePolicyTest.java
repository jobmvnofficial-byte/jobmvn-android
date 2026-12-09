import com.jobmvn.app.RoutePolicy;
public class RoutePolicyTest {
 public static void main(String[] args){
  String[] yes={"https://jobmvn.com/","https://jobmvn.com/jobs/fairs","https://jobmvn.com/jobs/blog/abc","https://jobmvn.com/login?next=/candidate","https://jobmvn.com/candidate/profile","https://jobmvn.com/jobs?state=Uttar%20Pradesh","https://jobmvn.com/account-deletion","https://www.jobmvn.com/jobs"};
  String[] no={"https://jobmvn.com/admin","https://jobmvn.com/recruiter/jobs","https://jobmvn.com/employer","https://jobmvn.com/ai-training","https://jobmvn.com/%61dmin","https://jobmvn.com/jobs/../admin","https://jobmvn.com/login?next=%2Fadmin","https://jobmvn.com.evil.test/","https://jobmvn.com@evil.test/","http://jobmvn.com/","file:///sdcard/a","https://jobmvn.com:444/","https://jobmvn.com/api/private","https://jobmvn.com/jobs/%2e%2e/admin"};
  int n=0; for(String x:yes){if(!RoutePolicy.isCandidate(x))throw new AssertionError(x);n++;}for(String x:no){if(RoutePolicy.isCandidate(x))throw new AssertionError(x);n++;}
  if(!RoutePolicy.isGoogleAuth("https://accounts.google.com/o/oauth2/v2/auth")||!RoutePolicy.isGoogleAuth("https://abc.supabase.co/auth/v1/authorize?provider=google")||RoutePolicy.isGoogleAuth("https://accounts.google.com.evil.test/"))throw new AssertionError("OAuth");n+=3;System.out.println(n+" navigation checks passed");
 }
}
