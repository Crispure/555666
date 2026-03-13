package com.hotelshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotelshare.entity.TravelNote;

public interface TravelNoteService extends IService<TravelNote> {
    TravelNote getTravelNoteById(Integer noteId);
}
