# 04 - Kubernetes Fundamentals — Practice

Source: [04 - Kubernetes Fundamentals](../notes/04-kubernetes.md)

## Practice Exercises

1. **Basic — Deploy and inspect a pod.** Apply a minimal deployment and check it:
   ```bash
   kubectl create deployment web --image=nginx:1.27 --replicas=2
   kubectl get pods -l app=web
   kubectl describe deployment web
   ```
   Expected output: 2 pods in `Running` state and a deployment showing `2/2` ready replicas.

2. **Intermediate — Expose and roll out an update.** 
   ```bash
   kubectl expose deployment web --port=80 --type=ClusterIP
   kubectl set image deployment/web nginx=nginx:1.27.1
   kubectl rollout status deployment/web
   kubectl rollout history deployment/web
   ```
   Expected: rollout completes successfully, service has a stable ClusterIP, and history shows a new revision.

3. **Challenge — Add health checks and resources.** Patch/apply a manifest with probes and limits:
   ```yaml
   resources:
     requests: { cpu: "100m", memory: "128Mi" }
     limits: { cpu: "250m", memory: "256Mi" }
   readinessProbe:
     httpGet: { path: /, port: 80 }
     initialDelaySeconds: 5
   ```
   Expected: `kubectl describe pod <name>` shows readiness probe configured; pods become `Ready` only after the probe passes and are restarted if liveness fails.
