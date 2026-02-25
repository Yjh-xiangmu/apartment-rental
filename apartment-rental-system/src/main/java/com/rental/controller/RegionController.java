package com.rental.controller;

import com.rental.common.Result;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 这是一个简易的地区管理，为了不让你改数据库表结构报错，我们暂时用内存模拟或者是简单的逻辑
// 如果你想要真实的数据库操作，需要创建 Region 表。
// 这里为了让你“后台有点东西看”，我们直接返回模拟数据，或者你之前的 region_id 逻辑。

@RestController
@RequestMapping("/region")
public class RegionController {

    // 模拟数据库
    private static List<Map<String, Object>> regions = new ArrayList<>();
    static {
        regions.add(new HashMap<String, Object>() {{ put("id", 1); put("name", "朝阳区"); put("code", "1001"); }});
        regions.add(new HashMap<String, Object>() {{ put("id", 2); put("name", "海淀区"); put("code", "1002"); }});
        regions.add(new HashMap<String, Object>() {{ put("id", 3); put("name", "西城区"); put("code", "1003"); }});
    }

    @GetMapping("/list")
    public Result list() {
        return Result.success(regions);
    }

    @PostMapping("/add")
    public Result add(@RequestBody Map<String, Object> region) {
        region.put("id", regions.size() + 1);
        regions.add(region);
        return Result.success("添加成功");
    }

    @PostMapping("/delete")
    public Result delete(@RequestParam Integer id) {
        regions.removeIf(r -> r.get("id").equals(id));
        return Result.success("删除成功");
    }
}