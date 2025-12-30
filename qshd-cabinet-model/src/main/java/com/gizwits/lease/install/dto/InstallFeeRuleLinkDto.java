package com.gizwits.lease.install.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gizwits.boot.sys.entity.SysUser;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.List;

@Data
public class InstallFeeRuleLinkDto {
	@NotEmpty
	private List<Integer> ruleIds;
	private List<Integer> agentIds;
	private List<Integer> operatorIds;
	@JsonIgnore
	private SysUser sysUser;
}
