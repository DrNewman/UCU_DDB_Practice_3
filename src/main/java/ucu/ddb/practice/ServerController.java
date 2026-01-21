package ucu.ddb.practice;

import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ServerController {

    private static final Logger log = LoggerFactory.getLogger(ServerController.class);

    private static final String MAP_NAME = "counter-map";
    private static final String COUNTER_KEY = "main-counter";

    private final HazelcastInstance hzInstance;

    @Autowired
    public ServerController(HazelcastInstance hzInstance) {
        this.hzInstance = hzInstance;
    }

    @PostMapping("/reset")
    public String resetCounter() {
        hzInstance.getMap(MAP_NAME).put(COUNTER_KEY, 0);
        hzInstance.getCPSubsystem().getAtomicLong(COUNTER_KEY).set(0);
        log.info("Counter in Hazelcast reset to 0");
        return "OK";
    }

    @PostMapping("/inc_p4")
    public String incP4() {
        IMap<String, Integer> map = hzInstance.getMap(MAP_NAME);

        Integer currentValue = map.getOrDefault(COUNTER_KEY, 0);

        map.put(COUNTER_KEY, currentValue + 1);

        return "OK";
    }

    @PostMapping("/inc_p5")
    public String incP5() {
        IMap<String, Integer> map = hzInstance.getMap(MAP_NAME);

        map.lock(COUNTER_KEY);
        try {
            Integer currentValue = map.getOrDefault(COUNTER_KEY, 0);
            map.put(COUNTER_KEY, currentValue + 1);
        } finally {
            map.unlock(COUNTER_KEY);
        }

        return "OK";
    }

    @PostMapping("/inc_p6")
    public String incP6() {
        IMap<String, Integer> map = hzInstance.getMap(MAP_NAME);

        while (true) {
            Integer currentValue = map.getOrDefault(COUNTER_KEY, 0);
            if (map.replace(COUNTER_KEY, currentValue, currentValue + 1)) {
                break;
            }
        }

        return "OK";
    }

    @PostMapping("/inc_p8")
    public String incP8() {
        com.hazelcast.cp.IAtomicLong counter = hzInstance.getCPSubsystem().getAtomicLong(COUNTER_KEY);

        counter.incrementAndGet();

        return "OK";
    }

    @GetMapping("/map_count")
    public int mapCount() {
        IMap<String, Integer> map = hzInstance.getMap(MAP_NAME);
        Integer value = map.get(COUNTER_KEY);
        return value != null ? value : 0;
    }

    @GetMapping("/atomic_count")
    public long atomicCount() {
        return hzInstance.getCPSubsystem().getAtomicLong(COUNTER_KEY).get();
    }
}