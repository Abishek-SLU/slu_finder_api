
package com.app.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeleteAccountDTO {

    private String password;

    private Boolean confirmed;
}
