/*-
 * #%L
 * OfficeFloor REST Spring Boot Starter
 * %%
 * Copyright (C) 2005 - 2026 Daniel Sagenschneider
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *      http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

package net.officefloor.spring.starter.rest.data;

import net.officefloor.frame.api.build.None;
import net.officefloor.frame.api.governance.Governance;
import net.officefloor.frame.api.governance.GovernanceContext;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;

/**
 * Spring Data transaction {@link Governance}.
 * 
 * @author Daniel Sagenschneider
 */
public class SpringDataTransactionGovernance implements Governance<PlatformTransactionManager, None> {

	/**
	 * {@link PlatformTransactionManager}.
	 */
	private final PlatformTransactionManager transactionManager;

	/**
	 * {@link TransactionStatus} of the started transaction.
	 */
	private final TransactionStatus transaction;

	/**
	 * Instantiate.
	 *
	 * @param transactionManager {@link PlatformTransactionManager}.
	 * @param transaction        {@link TransactionStatus} of the started transaction.
	 */
	public SpringDataTransactionGovernance(PlatformTransactionManager transactionManager,
										   TransactionStatus transaction) {
		this.transactionManager = transactionManager;
		this.transaction = transaction;
	}

	/*
	 * ================== Governance ========================
	 */

	@Override
	public void governManagedObject(PlatformTransactionManager managedObject, GovernanceContext<None> context)
			throws Throwable {
		// Transaction already started, so nothing further required
	}

	@Override
	public void enforceGovernance(GovernanceContext<None> context) throws Throwable {
		this.transactionManager.commit(this.transaction);
	}

	@Override
	public void disregardGovernance(GovernanceContext<None> context) throws Throwable {
		this.transactionManager.rollback(this.transaction);
	}

}
