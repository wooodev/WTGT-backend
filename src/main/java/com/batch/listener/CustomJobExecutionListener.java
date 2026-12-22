package com.batch.listener;

import java.util.List;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.StepExecution;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class CustomJobExecutionListener implements JobExecutionListener {
	@Override
	public void beforeJob(JobExecution jobExecution) {
		log.info("[배치 Job 시작] Job 이름 : {}, Job Id : {}",
				jobExecution.getJobInstance().getJobName(), jobExecution.getId());
		log.info("Job Parameter : {}", jobExecution.getJobParameters());
	}

	@Override
	public void afterJob(JobExecution jobExecution) {
		// 상세 단계는 실패해도 다음 단계로 넘어가므로, 실패한 단계가 하나라도 있으면 Job도 FAILED로 표시
		// (실패 후 다음 단계로 넘어간 단계는 Spring Batch가 FAILED를 ABANDONED로 바꾸므로 둘 다 확인)
		List<String> failedSteps = jobExecution.getStepExecutions().stream()
				.filter(step -> step.getStatus().isUnsuccessful())
				.map(StepExecution::getStepName)
				.toList();
		if (!failedSteps.isEmpty()) {
			jobExecution.setStatus(BatchStatus.FAILED);
			jobExecution.setExitStatus(ExitStatus.FAILED.addExitDescription("실패한 단계: " + String.join(", ", failedSteps)));
			log.error("실패한 단계 : {}", failedSteps);
		}

		log.info("[배치 JOB 종료] Job 이름: {}, Job Id : {}, 상태 : {}",
				jobExecution.getJobInstance().getJobName(), jobExecution.getJobId(), jobExecution.getStatus());

		if (jobExecution.getStatus().isUnsuccessful()) {
			log.error("Job {} 이 상태 {} 로 완료 되었습니다. 실패 : {}",
					jobExecution.getJobInstance().getJobName(), jobExecution.getStatus(), jobExecution.getAllFailureExceptions());
		}
	}
}
