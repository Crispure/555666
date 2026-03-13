package com.hotelshare.service.impl;

import com.hotelshare.entity.TravelNote;
import com.hotelshare.mapper.TravelNoteMapper;
import com.hotelshare.service.TravelNoteService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class TravelNoteServiceImpl extends ServiceImpl<TravelNoteMapper, TravelNote> implements TravelNoteService {
    @Override
    public TravelNote getTravelNoteById(Integer noteId) {
        return baseMapper.selectById(noteId);
    }
}