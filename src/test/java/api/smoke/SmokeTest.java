package api.smoke;

import base.BaseTest;
import base.Groups;

import io.restassured.response.Response;
import models.dto.EligibilityCheckRequest;
import models.dto.EligibilityCheckResponse;
import models.dto.MeResponse;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.AuthSteps;
import utils.EligibilityProfile;
import utils.TestUser;


public class SmokeTest extends BaseTest {

    @Test(groups = Groups.SMOKE)
    public void healthIsUp() {
        Response response = health.health();
        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertEquals(response.jsonPath().getString("status"), "UP");
    }

    @Test(groups = Groups.SMOKE)
    public void livenessAndReadinessAreUP() {
        Response responseLiveness = health.liveness();
        Assert.assertEquals(responseLiveness.statusCode(), 200);
        Response responseReadiness = health.readiness();
        Assert.assertEquals(responseReadiness.statusCode(), 200);

    }

    @Test(groups = Groups.SMOKE)
    public void baselineProfileIsSelfServiceOk() {
        EligibilityCheckRequest request = EligibilityProfile.baseline().toRequest();
        Response response = eligibility.check(request);
        Assert.assertEquals(response.statusCode(), 200);

        EligibilityCheckResponse result = response.as(EligibilityCheckResponse.class);
        Assert.assertEquals(result.decision(), "SELF_SERVICE_OK");
        Assert.assertTrue(result.reasons().isEmpty());
    }

    @Test(groups = Groups.SMOKE)
    public void smokeUserCanLogInAndSeeThemselves() {
        TestUser user = AuthSteps.loginSmokeUser();
        Response response = auth.me(user.accessToken());
        Assert.assertEquals(response.statusCode(), 200);

        MeResponse me = response.as(MeResponse.class);
        Assert.assertEquals(me.email(), user.email());
    }
}
