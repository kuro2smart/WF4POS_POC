package th.co.muangthai.wf4pos.revamp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ApplicationTests {

    @Test
    void contextLoads() {
        /*HttpHeaders headers = new HttpHeaders();
        restTemplate = new RestTemplate();

        String apiKeyName = "X-API-KEY";
        String apiKey = "xxxx";
        headers.set(apiKeyName, apiKey);
        headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
        headers.setContentType(MediaType.APPLICATION_JSON);
        String requestBodyJson = "{}";
        HttpEntity<Void> entity = new HttpEntity(headers);

        String fullUrl = "https://wf4pos-revamp.datanow-svn.com/wf4pos-revamp/api/data/v1/get-work-list";
        try {
            Object ibj = restTemplate.exchange(
                    fullUrl,
                    HttpMethod.GET,
                    entity,
                    Object.class
            );
            System.out.println("");
        } catch (Exception e) {
            e.printStackTrace();
        }*/
    }

}
