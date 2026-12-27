/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.knowledge.base.internal.helper;

import com.liferay.knowledge.base.model.KBArticle;
import com.liferay.portal.kernel.exception.PortalException;

import java.util.List;

/**
 * @author Adolfo Pérez
 */
public abstract class BaseKBArticleSiblingNavigationHelper {

	public KBArticle[] getPreviousAndNextKBArticles(KBArticle kbArticle)
		throws PortalException {

		KBArticle[] previousAndNextKBArticles =
			_getPreviousAndNextSiblingKBArticles(kbArticle);

		KBArticle previousKBArticle = _getPreviousKBArticle(
			kbArticle, previousAndNextKBArticles[0]);
		KBArticle nextKBArticle = _getNextKBArticle(
			kbArticle, previousAndNextKBArticles[2]);

		return new KBArticle[] {previousKBArticle, kbArticle, nextKBArticle};
	}

	protected abstract KBArticle fetchFirstChildKBArticle(KBArticle kbArticle);

	protected abstract KBArticle fetchLastChildKBArticle(
		KBArticle previousKBArticle);

	protected abstract List<KBArticle> findChildKBArticles(KBArticle kbArticle);

	private KBArticle _getNextAncestorKBArticle(
			KBArticle kbArticle, KBArticle nextKBArticle)
		throws PortalException {

		if (nextKBArticle != null) {
			return nextKBArticle;
		}

		KBArticle parentKBArticle = kbArticle.getParentKBArticle();

		if (parentKBArticle == null) {
			return null;
		}

		KBArticle[] previousAndNextKBArticles =
			_getPreviousAndNextSiblingKBArticles(parentKBArticle);

		return _getNextAncestorKBArticle(
			parentKBArticle, previousAndNextKBArticles[2]);
	}

	private KBArticle _getNextKBArticle(
			KBArticle kbArticle, KBArticle nextKBArticle)
		throws PortalException {

		KBArticle firstChildKBArticle = fetchFirstChildKBArticle(kbArticle);

		if (firstChildKBArticle != null) {
			return firstChildKBArticle;
		}

		return _getNextAncestorKBArticle(kbArticle, nextKBArticle);
	}

	private KBArticle[] _getPreviousAndNextSiblingKBArticles(
		KBArticle kbArticle) {

		KBArticle[] previousAndNextKBArticles = {null, kbArticle, null};

		List<KBArticle> kbArticles = findChildKBArticles(kbArticle);

		for (int i = 0; i < kbArticles.size(); i++) {
			KBArticle curKBArticle = kbArticles.get(i);

			if (curKBArticle.getResourcePrimKey() !=
					kbArticle.getResourcePrimKey()) {

				continue;
			}

			if (i > 0) {
				previousAndNextKBArticles[0] = kbArticles.get(i - 1);
			}

			if (i < (kbArticles.size() - 1)) {
				previousAndNextKBArticles[2] = kbArticles.get(i + 1);
			}

			break;
		}

		return previousAndNextKBArticles;
	}

	private KBArticle _getPreviousKBArticle(
			KBArticle kbArticle, KBArticle previousKBArticle)
		throws PortalException {

		if (previousKBArticle == null) {
			return kbArticle.getParentKBArticle();
		}

		KBArticle lastSiblingChildKBArticle = fetchLastChildKBArticle(
			previousKBArticle);

		if (lastSiblingChildKBArticle == null) {
			return previousKBArticle;
		}

		return lastSiblingChildKBArticle;
	}

}