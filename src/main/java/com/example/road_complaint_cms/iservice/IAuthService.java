
package com.example.road_complaint_cms.iservice;

import com.example.road_complaint_cms.dto.request.LoginRequest;
import com.example.road_complaint_cms.dto.response.LoginResponse;

public interface IAuthService {

    LoginResponse login(LoginRequest request);
}
