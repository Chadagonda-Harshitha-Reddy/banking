import { useEffect, useMemo, useState } from "react";
import { useParams } from "react-router-dom";
import PageHeader from "../../../components/shared/PageHeader.jsx";
import Loader from "../../../components/shared/Loader.jsx";
import AccountCard from "../components/AccountCard.jsx";
import { accountService } from "../../customers/services/accountService.js";

export default function AccountDetailsPage() {
  const { accountId } = useParams();

  // normalize ID once
  const id = useMemo(() => Number(accountId), [accountId]);

  const [loading, setLoading] = useState(true);
  const [mutating, setMutating] = useState(false);
  const [account, setAccount] = useState(null);
  const [error, setError] = useState("");

  const getErrMsg = (e) =>
    e?.response?.data?.message ||
    e?.response?.data?.error ||
    e?.message ||
    "Something went wrong";

  //  FETCH ACCOUNT (backend returns DIRECT object)
  const load = async () => {
    if (!id || Number.isNaN(id)) {
      setError("Invalid Account ID");
      setLoading(false);
      return;
    }

    try {
      setLoading(true);
      setError("");

      const data = await accountService.getById(id);

      //  DIRECT assignment (matches backend exactly)
      setAccount(data);
    } catch (e) {
      setError(getErrMsg(e));
      setAccount(null);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  //  ACTIVATE
  const activate = async () => {
    if (!id) return;

    try {
      setMutating(true);
      setError("");

      const updated = await accountService.activate(id);

      //  backend returns updated Account
      setAccount(updated);
    } catch (e) {
      setError(getErrMsg(e));
    } finally {
      setMutating(false);
    }
  };

  //  DEACTIVATE
  const deactivate = async () => {
    if (!id) return;

    try {
      setMutating(true);
      setError("");

      const updated = await accountService.deactivate(id);

      //  backend returns updated Account
      setAccount(updated);
    } catch (e) {
      setError(getErrMsg(e));
    } finally {
      setMutating(false);
    }
  };

  const status = account?.status; // ACTIVE / INACTIVE
  const canActivate = status !== "ACTIVE";
  const canDeactivate = status !== "INACTIVE";

  return (
    <>
      <PageHeader
        title="Account Details"
        subtitle={`Account Number: ${account?.accountnumber || accountId}`}
        right={
          <div className="d-flex gap-2">
            <button
              className="btn btn-success btn-sm"
              onClick={activate}
              disabled={loading || mutating || !canActivate}
            >
              Activate
            </button>

            <button
              className="btn btn-secondary btn-sm"
              onClick={deactivate}
              disabled={loading || mutating || !canDeactivate}
            >
              Deactivate
            </button>
          </div>
        }
      />

      {loading && <Loader />}

      {error && (
        <div className="alert alert-danger mt-2">
          {error}
        </div>
      )}

      {!loading && !error && account && (
        <AccountCard account={account} />
      )}
    </>
  );
}