package ucu.ddb.practice;

import com.hazelcast.client.HazelcastClient;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.core.HazelcastInstance;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HazelcastConfiguration {

    @Value("${hazelcast.addresses}")
    private String hzAddresses;

    @Bean
    public HazelcastInstance hazelcastInstance() {
        ClientConfig clientConfig = new ClientConfig();
        String[] addresses = hzAddresses.split(",");
        clientConfig.getNetworkConfig().addAddress(addresses);
        clientConfig.setClusterName("dev");

//        clientConfig.getNetworkConfig().setRedoOperation(true);

        return HazelcastClient.newHazelcastClient(clientConfig);
    }
}