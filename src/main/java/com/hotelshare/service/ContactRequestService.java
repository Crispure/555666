package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.entity.ContactRequest;
import java.util.List;
import java.util.Map;

public interface ContactRequestService extends IService<ContactRequest> {
    List<Map<String, Object>> getReceivedContacts(Integer userId);
    List<Map<String, Object>> getSentContacts(Integer userId);
    boolean hasContacted(Integer requestId, Integer userId);
}
