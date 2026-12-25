/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osb.patcher.web.internal.validator;

import com.liferay.osb.patcher.constants.WorkflowConstants;
import com.liferay.osb.patcher.model.PatcherBuild;
import com.liferay.osb.patcher.model.PatcherFix;
import com.liferay.osb.patcher.model.PatcherFixPack;
import com.liferay.osb.patcher.service.PatcherBuildLocalServiceUtil;
import com.liferay.osb.patcher.service.PatcherFixLocalServiceUtil;
import com.liferay.osb.patcher.util.JenkinsUtil;
import com.liferay.osb.patcher.util.PatcherFixPackUtil;
import com.liferay.osb.patcher.util.PatcherFixRelUtil;
import com.liferay.osb.patcher.util.PatcherFixUtil;
import com.liferay.osb.patcher.util.PatcherScanUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.Validator;

import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author Eudaldo Alonso
 */
public class PatcherFixPackValidator {

	public PatcherFixPackValidator(HttpServletRequest httpServletRequest) {
		_httpServletRequest = httpServletRequest;
	}

	public void validateBuild(PatcherFixPack patcherFixPack) throws Exception {
		String message = JenkinsUtil.validateJenkinsSetup(
			patcherFixPack.getCompanyId());

		if (Validator.isNotNull(message)) {
			throw new PortalException(message);
		}

		PatcherBuild patcherBuild =
			PatcherBuildLocalServiceUtil.fetchPatcherBuild(
				patcherFixPack.getPatcherBuildId());

		if (patcherBuild == null) {
			throw new PortalException(
				"the-fix-pack-cannot-be-built-because-it-is-not-merged");
		}

		PatcherFix patcherFix = PatcherFixLocalServiceUtil.getPatcherFix(
			patcherBuild.getPatcherFixId());

		if (Validator.isNull(patcherFix.getGitHash())) {
			throw new PortalException(
				"the-fix-pack-cannot-be-built-because-it-is-not-merged");
		}
	}

	public void validateSetBuild(PatcherFixPack patcherFixPack)
		throws Exception {

		Set<Long> addPatcherFixIds = new HashSet<>();

		Set<Long> removePatcherFixIds = new HashSet<>();

		List<Long> patcherFixPackPatcherFixIds = new ArrayList<>();

		List<PatcherFix> patcherFixPackPatcherFixes =
			PatcherFixLocalServiceUtil.getPatcherFixPackPatcherFixes(
				patcherFixPack.getPatcherFixPackId());

		for (PatcherFix patcherFixPackPatcherFix : patcherFixPackPatcherFixes) {
			patcherFixPackPatcherFixIds.add(
				patcherFixPackPatcherFix.getPatcherFixId());

			if (patcherFixPackPatcherFix.isLatestFix()) {
				continue;
			}

			removePatcherFixIds.add(patcherFixPackPatcherFix.getPatcherFixId());

			PatcherFix latestPatcherFix =
				PatcherFixUtil.fetchPatcherFixByLatestFix(
					patcherFixPackPatcherFix.getKey());

			addPatcherFixIds.add(latestPatcherFix.getPatcherFixId());
		}

		List<Long> allPatcherFixIds = PatcherFixUtil.getPatcherFixIds(
			patcherFixPack);

		List<Long> copiedAllPatcherFixIds = ListUtil.copy(allPatcherFixIds);

		PatcherScanUtil.refinePatcherFixIds(allPatcherFixIds);

		List<Long> parentPatcherFixIds =
			PatcherFixRelUtil.getParentPatcherFixIds(
				allPatcherFixIds, copiedAllPatcherFixIds);

		for (long parentPatcherFixId : parentPatcherFixIds) {
			if (patcherFixPackPatcherFixIds.contains(parentPatcherFixId)) {
				continue;
			}

			parentPatcherFixIds.remove(parentPatcherFixId);
		}

		removePatcherFixIds.addAll(parentPatcherFixIds);

		addPatcherFixIds.addAll(
			PatcherFixRelUtil.getChildPatcherFixIds(
				allPatcherFixIds, copiedAllPatcherFixIds));

		if (!addPatcherFixIds.isEmpty() || !removePatcherFixIds.isEmpty()) {
			throw new PortalException(
				LanguageUtil.format(
					_httpServletRequest,
					"the-fix-pack-cannot-be-merged-as-x-needs-to-be-removed-" +
						"and-x-needs-to-be-added",
					new Object[] {removePatcherFixIds, addPatcherFixIds}));
		}

		_validatePreviousPatcherFixPacks(patcherFixPack);
	}

	private void _validatePreviousPatcherFixPacks(PatcherFixPack patcherFixPack)
		throws Exception {

		List<PatcherFixPack> patcherFixPackVersions =
			PatcherFixPackUtil.getPatcherFixPackVersions(patcherFixPack, true);

		for (PatcherFixPack patcherFixPackVersion : patcherFixPackVersions) {
			if (patcherFixPackVersion.getStatus() ==
					WorkflowConstants.STATUS_FIX_PACK_UNDER_DEVELOPMENT) {

				throw new PortalException(
					"all-previous-fix-packs-of-the-same-component-must-no-" +
						"longer-be-under-development");
			}

			PatcherBuild patcherBuild =
				PatcherBuildLocalServiceUtil.fetchPatcherBuild(
					patcherFixPackVersion.getPatcherBuildId());

			if (patcherBuild == null) {
				throw new PortalException(
					"all-previous-fix-packs-of-the-same-component-must-" +
						"complete-merging");
			}

			PatcherFix patcherFix = PatcherFixLocalServiceUtil.getPatcherFix(
				patcherBuild.getPatcherFixId());

			if (Validator.isNull(patcherFix.getGitHash())) {
				throw new PortalException(
					"all-previous-fix-packs-of-the-same-component-must-" +
						"complete-merging");
			}
		}
	}

	private final HttpServletRequest _httpServletRequest;

}